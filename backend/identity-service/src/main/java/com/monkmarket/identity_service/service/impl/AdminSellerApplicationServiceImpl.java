package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.common.enums.SellerDocumentStatus;
import com.monkmarket.identity_service.common.enums.SellerDocumentType;
import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.dto.response.*;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.entity.user.Role;
import com.monkmarket.identity_service.entity.user.User;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.mapper.*;
import com.monkmarket.identity_service.repository.*;
import com.monkmarket.identity_service.service.AdminSellerApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSellerApplicationServiceImpl implements AdminSellerApplicationService {

    private final SellerProfileRepository sellerProfileRepository;
    private final AdminSellerApplicationMapper adminSellerApplicationMapper;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final SellerDocumentRepository sellerDocumentRepository;
    private final SellerDocumentMapper sellerDocumentMapper;
    private final AdminSellerProfileMapper adminSellerProfileMapper;
    private final SellerBankAccountRepository sellerBankAccountRepository;
    private final SellerPickupAddressRepository sellerPickupAddressRepository;
    private final AdminSellerBankAccountMapper adminSellerBankAccountMapper;
    private final SellerPickupAddressMapper sellerPickupAddressMapper;


    @Override
    public Page<AdminSellerApplicationResponseDto> getApplications(SellerStatus status, Pageable pageable) {
        Page<SellerProfile> profiles = (status == null) ? sellerProfileRepository.findAllBy(pageable) : sellerProfileRepository.findAllBySellerStatus(status, pageable);

        return profiles.map(adminSellerApplicationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminSellerProfileResponseDto getApplication(UUID sellerId) {
        SellerProfile sellerInfo = sellerProfileRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Seller application" , sellerId));

        User user = userRepository.findById(sellerId).orElseThrow(()-> AppException.notFound("Seller application" , sellerId));

        List<SellerDocument> documents = sellerDocumentRepository.findAllBySellerIdOrderByUploadedAtDesc(sellerId);
        List<SellerDocumentResponseDto> documentResponse = documents.stream().map(sellerDocumentMapper::toDto).toList();

        return toFullProfileResponse(sellerInfo, user);
    }

    @Override
    @Transactional
    public AdminSellerProfileResponseDto reviewApplication(UUID sellerId, UUID adminId) {
        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")) {
            throw AppException.forbidden("Admin access required");
        }

        User seller = userRepository.findById(sellerId).orElseThrow(()-> AppException.notFound("Seller doesn't exists ", sellerId));


        SellerProfile sellerInfo = sellerProfileRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Seller doesn't exists ", sellerId));

        if(sellerInfo.getSellerStatus() != SellerStatus.PENDING){
            throw AppException.conflict(
                    "Only pending applications can be reviewed"
            );
        }

        List<SellerDocument> sellerDocuments = sellerDocumentRepository.findAllBySellerIdOrderByUploadedAtDesc(sellerId);

        List<SellerDocumentResponseDto> sellerDocumentsResponseList = sellerDocuments.stream().map(sellerDocumentMapper::toDto).toList();


        LocalDateTime now = LocalDateTime.now();
        sellerInfo.setReviewedAt(now);
        sellerInfo.setReviewedBy(adminId);


        sellerInfo.setSellerStatus(SellerStatus.UNDER_REVIEW);
        sellerProfileRepository.save(sellerInfo);


        return toFullProfileResponse(sellerInfo, seller);
    }

    @Override
    @Transactional
    public AdminSellerApplicationResponseDto approveApplication(UUID sellerId, UUID adminId) {
        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")){
            throw AppException.forbidden("Admin access required");
        }

        SellerProfile profile = sellerProfileRepository.findById(sellerId).orElseThrow(()-> AppException.notFound("Seller doesn't exists ", sellerId));

        if (profile.getSellerStatus() != SellerStatus.UNDER_REVIEW) {
            throw AppException.conflict(
                    "Only applications under review can be approved"
            );
        }


        SellerDocument panDocument = sellerDocumentRepository.findBySellerIdAndDocumentType(sellerId, SellerDocumentType.PAN_CARD).orElseThrow(()->  AppException.notFound("Pan Card is not uploaded", sellerId));

        SellerDocument gstDocument = sellerDocumentRepository.findBySellerIdAndDocumentType(sellerId, SellerDocumentType.GST_CERTIFICATE).orElseThrow(()->  AppException.notFound("GST Certificate is not uploaded", sellerId  ));

        if(panDocument.getStatus() != SellerDocumentStatus.VERIFIED || gstDocument.getStatus() != SellerDocumentStatus.VERIFIED){
            throw AppException.forbidden("Pan and GST documents must be verified before any approval");
        }


        List<String> currentRoles = roleRepository.findRoleNamesByUserId(sellerId);
        if (currentRoles == null || !currentRoles.contains("SELLER")) {
            Role sellerRole = roleRepository.findByRoleName("SELLER")
                    .orElseThrow(() -> AppException.conflict(
                            "Role SELLER is missing - did the Flyway seed migration run?"
                    ));

            User seller = userRepository.findById(sellerId)
                    .orElseThrow(() -> AppException.notFound("Seller user", sellerId));
            seller.addRole(sellerRole);
            userRepository.save(seller);
        }

        LocalDateTime now = LocalDateTime.now();
        profile.setApprovedAt(now);

        profile.setSellerStatus(SellerStatus.APPROVED);
        sellerProfileRepository.save(profile);

        return adminSellerApplicationMapper.toDto(profile);

    }

    @Override
    @Transactional
    public AdminSellerApplicationResponseDto rejectApplication(UUID sellerId, UUID adminId, String reason) {

        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")){
            throw AppException.forbidden("Admin access required");
        }

        SellerProfile profile = sellerProfileRepository.findById(sellerId).orElseThrow(()-> AppException.notFound("Seller doesn't exists ", sellerId));

        if (profile.getSellerStatus() != SellerStatus.UNDER_REVIEW) {
            throw AppException.conflict(
                    "Only applications under review can be rejected"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        profile.setSellerStatus(SellerStatus.REJECTED);
        profile.setRejectionReason(reason.trim());
        profile.setReviewedBy(adminId);
        profile.setReviewedAt(now);

        sellerProfileRepository.save(profile);

        return adminSellerApplicationMapper.toDto(profile);
    }

    private AdminSellerProfileResponseDto toFullProfileResponse(SellerProfile profile, User user) {
        List<SellerDocumentResponseDto> documents = sellerDocumentRepository
                .findAllBySellerIdOrderByUploadedAtDesc(profile.getSellerId())
                .stream()
                .map(sellerDocumentMapper::toDto)
                .toList();

        SellerBankAccount bankAccount = sellerBankAccountRepository
                .findBySellerId(profile.getSellerId())
                .orElse(null);

        AdminSellerBankAccountResponseDto bankAccountResponse = bankAccount == null
                ? null : adminSellerBankAccountMapper.toDto(bankAccount);

        List<SellerPickupAddressResponseDto> pickupAddresses = sellerPickupAddressRepository
                .findAllBySellerIdOrderByCreatedAtAsc(profile.getSellerId())
                .stream()
                .map(sellerPickupAddressMapper::toDto)
                .toList();

        return adminSellerProfileMapper.toDto(
                profile,
                user,
                documents,
                bankAccountResponse,
                pickupAddresses
        );
    }
}
