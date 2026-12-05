package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.common.enums.*;
import com.monkmarket.identity_service.dto.internal.ObjectMetadata;
import com.monkmarket.identity_service.dto.request.CreateUploadRequestDto;
import com.monkmarket.identity_service.dto.response.UploadCommitResponseDto;
import com.monkmarket.identity_service.dto.response.UploadLinkResponseDto;
import com.monkmarket.identity_service.entity.helper.UploadTracking;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.entity.user.User;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.repository.SellerDocumentRepository;
import com.monkmarket.identity_service.repository.SellerProfileRepository;
import com.monkmarket.identity_service.repository.UploadTrackingRepository;
import com.monkmarket.identity_service.repository.UserRepository;
import com.monkmarket.identity_service.service.UploadService;
import com.monkmarket.identity_service.storage.ObjectStorage;
import com.monkmarket.identity_service.storage.S3StorageProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
public class UploadServiceImpl implements UploadService {
    private final ObjectStorage storage;
    private final S3StorageProperties properties;
    private final UploadTrackingRepository uploads;
    private final SellerProfileRepository sellers;
    private final SellerDocumentRepository documents;
    private final UserRepository users;

    public UploadServiceImpl(ObjectStorage storage, S3StorageProperties properties, UploadTrackingRepository uploads, SellerProfileRepository sellers, SellerDocumentRepository documents, UserRepository users) {
        this.properties = properties;
        this.uploads = uploads;
        this.storage = storage;
        this.sellers = sellers;
        this.documents = documents;
        this.users = users;
    }

    @Override
    @Transactional
    public UploadLinkResponseDto create(UUID owner, CreateUploadRequestDto request) {
        String type = request.contentType().toLowerCase(Locale.ROOT).trim();

        long max = maxSize(request.purpose(), type);
        if(max == 0 || request.sizeBytes() > max) throw AppException.badRequest("Unsupported file type or file exceeds the size limit for this purpose");


        Instant now = Instant.now();

        long pending = uploads.countByOwnerIdAndStatusAndExpiresAtAfter(owner, State.PENDING, now);
        if(pending > 10) throw AppException.conflict("Too many pending uploads; save or wait for existing uploads to expire");

        if(uploads.countByOwnerIdAndCreatedAtAfter(owner, now.minus(Duration.ofHours(1))) >= 30)
            throw AppException.conflict("Upload-link request limit exceeded");

        if(request.purpose() == Purpose.KYC_DOCUMENT || request.purpose() == Purpose.SHOP_LOGO){
            SellerProfile seller = sellers.findById(owner).orElseThrow(() -> AppException.forbidden("Apply as a seller before uploading seller files"));

            if(seller.getSellerStatus() != SellerStatus.PENDING && seller.getSellerStatus() != SellerStatus.REJECTED){
                throw AppException.forbidden("Seller files can only be changed while the application is pending or rejected");
            }
        }

        Instant expiry = now.plus(Duration.ofMinutes(Math.max(1, properties.uploadLinkMinutes())));
        String key = "tmp/" + owner + "/" + request.purpose().name().toLowerCase(Locale.ROOT) + "/" + UUID.randomUUID();

        UploadTracking tracking = UploadTracking.builder().ownerId(owner).purpose(request.purpose()).temporaryKey(key).declaredContentType(type).declaredSizeBytes(request.sizeBytes()).status(State.PENDING).createdAt(now).expiresAt(expiry).build();

        uploads.save(tracking);
        log.info("Upload link issued uploadId={} ownerId={} purpose={} expiresAt={}", tracking.getUploadId(), owner, request.purpose(), expiry);

        return new UploadLinkResponseDto(key, storage.createUploadUrl(key, type, Duration.between(now, expiry)).toString(), expiry, type);
    }


    @Override
    @Transactional
    public UploadCommitResponseDto confirm(UUID owner, String key, SellerDocumentType documentType) {
        UploadTracking tracking =
                uploads.findByTemporaryKeyAndOwnerIdForUpdate(key, owner)
                        .orElseThrow(() -> AppException.notFound("Upload", key));
        if (tracking.getStatus() == State.CONFIRMED) return responseFor(tracking.getFinalKey());
        if((tracking.getStatus() != State.PENDING) || !(tracking.getExpiresAt().isAfter(Instant.now()))){
            if(tracking.getStatus() == State.PENDING) tracking.setStatus(State.EXPIRED);
            throw AppException.conflict("Upload is expired or is not pending");
        }

        ObjectMetadata metadata;

        try{
            metadata = storage.head(key);
        }catch(RuntimeException e){
            throw AppException.badRequest("Uploaded object was not found in storage");
        }

        if(metadata.size() != tracking.getDeclaredSizeBytes() || !tracking.getDeclaredContentType().equalsIgnoreCase(metadata.contentType())){
            storage.delete(key);
            log.warn("Upload rejected uploadId={} ownerId={} reason=metadata_mismatch", tracking.getUploadId(), owner);
            throw AppException.badRequest("Uploaded object type or size does not match the declared values");
        }

        String finalKey;
        switch (tracking.getPurpose()) {
            case AVATAR -> finalKey = "avatars/" + owner + "/" + tracking.getUploadId();
            case SHOP_LOGO -> finalKey = "shops/" + owner + "/" + tracking.getUploadId();
            case KYC_DOCUMENT -> finalKey = "kyc/" + owner + "/" + (documentType == null ? "document" : documentType.name().toLowerCase(Locale.ROOT)) + "/" + tracking.getUploadId();
            default -> throw AppException.badRequest("Unsupported upload purpose");
        }

        String oldKeyToDelete = null;

        if(tracking.getPurpose() == Purpose.KYC_DOCUMENT || tracking.getPurpose() == Purpose.SHOP_LOGO){
            SellerProfile seller = sellers.findById(owner).orElseThrow(() -> AppException.forbidden("Seller application required"));

            if(seller.getSellerStatus() != SellerStatus.PENDING && seller.getSellerStatus() != SellerStatus.REJECTED) {
                throw AppException.forbidden("Seller application is locked");
            }

            if (tracking.getPurpose() == Purpose.KYC_DOCUMENT) {
                if (documentType == null) throw AppException.badRequest("documentType is required for KYC_DOCUMENT");

                SellerDocument document = documents.findBySellerIdAndDocumentType(owner, documentType).orElseGet(() -> SellerDocument.builder().sellerId(owner).documentType(documentType).build());

                if (document.getStatus() == SellerDocumentStatus.VERIFIED) throw AppException.forbidden("Verified documents cannot be replaced");

                String oldKey = document.getStorageKey();
                storage.copy(key, finalKey);
                document.setStorageKey(finalKey);
                document.setStatus(SellerDocumentStatus.PENDING);
                document.setRejectionReason(null);
                document.setReviewedAt(null);
                document.setReviewedBy(null);
                documents.save(document);

                if (oldKey != null && !oldKey.equals(finalKey)) oldKeyToDelete = oldKey;
            }else {
                String oldKey = seller.getShopLogoStorageKey();
                storage.copy(key, finalKey);
                seller.setShopLogoStorageKey(finalKey);
                sellers.save(seller);
                if(oldKey != null && !oldKey.equals(finalKey)){
                    oldKeyToDelete = oldKey;
                }
            }
        }else {
            User user = users.findById(owner).orElseThrow(() -> AppException.notFound("User", owner));
            String oldUrl = user.getProfileImageUrl();
            storage.copy(key, finalKey);
            user.setProfileImageUrl(finalKey);
            users.save(user);
            if (oldUrl != null && oldUrl.startsWith("avatars/") && !oldUrl.equals(finalKey)) oldKeyToDelete = oldUrl;
        }
        tracking.setStatus(State.CONFIRMED);
        tracking.setConfirmedAt(Instant.now());
        tracking.setFinalKey(finalKey);

        deleteAfterCommit(key, oldKeyToDelete);

        log.info("Upload committed uploadId={} ownerId={} purpose={}", tracking.getUploadId(), owner, tracking.getPurpose());
        return responseFor(finalKey);
    }

    private void deleteAfterCommit(String temporaryKey, String previousFinalKey) {
        Runnable cleanup = () -> {
            try { storage.delete(temporaryKey); } catch (RuntimeException ex) { log.warn("Temporary object cleanup failed"); }
            if (previousFinalKey != null) {
                try { storage.delete(previousFinalKey); } catch (RuntimeException ex) { log.warn("Previous object cleanup failed"); }
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { cleanup.run(); }
            });
        } else {
            cleanup.run();
        }
    }

    @Override
    @Transactional
    @Scheduled(fixedDelayString = "${app.storage.expiry-sweep-ms:60000}")
    public void expirePendingUploads() {
        var expired = uploads.findByStatusAndExpiresAtBefore(State.PENDING, Instant.now());
        for (UploadTracking tracking : expired) tracking.setStatus(State.EXPIRED);

        if (!expired.isEmpty()) {
            uploads.saveAll(expired);
            log.info("Expired pending upload records count={}", expired.size());
        }
    }

    @Override
    public String downloadLink(UUID owner, String key) {
        boolean documentOwned = key != null && documents.existsBySellerIdAndStorageKey(owner, key);
        boolean shopLogoOwned = key != null && sellers.findById(owner).map(seller -> key.equals(seller.getShopLogoStorageKey())).orElse(false);

        if (!documentOwned && !shopLogoOwned) {
            throw AppException.notFound("Private file", key);
        }

        return storage.createDownloadUrl(key, Duration.ofMinutes(Math.max(1, properties.downloadLinkMinutes()))).toString();
    }

    private UploadCommitResponseDto responseFor(String key) {
        boolean isPublic = key != null && (key.startsWith("avatars/") || key.startsWith("shops/"));
        String base = properties.publicBaseUrl();
        String url = isPublic && base != null && !base.isBlank() ? base.replaceAll("/$", "") + "/" + key : null;
        return new UploadCommitResponseDto(key, url);
    }


    private long maxSize(Purpose purpose, String contentType) {
        return switch (purpose) {
            case AVATAR, SHOP_LOGO -> (contentType.equals("image/png") || contentType.equals("image/jpeg") || contentType.equals("image/webp")) ? 5L * 1024 * 1024 : 0;
            case KYC_DOCUMENT -> (contentType.equals("application/pdf") || contentType.equals("image/png") || contentType.equals("image/jpeg")) ? 10L * 1024 * 1024 : 0;
        };
    }
}
