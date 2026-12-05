package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.common.enums.SellerDocumentStatus;
import com.monkmarket.identity_service.common.enums.SellerDocumentType;
import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.dto.request.SellerApplicationRequestDto;
import com.monkmarket.identity_service.dto.response.SellerApplicationDetailsResponseDto;
import com.monkmarket.identity_service.dto.response.SellerApplicationStatusResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.entity.user.User;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.mapper.SellerApplicationMapper;
import com.monkmarket.identity_service.repository.*;
import com.monkmarket.identity_service.service.SellerApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SellerApplicationServiceImpl  implements SellerApplicationService {

    private final SellerProfileRepository sellerProfileRepository;
    private final SellerDocumentRepository sellerDocumentRepository;
    private final SellerPickupAddressRepository sellerPickupAddressRepository;
    private final SellerBankAccountRepository sellerBankAccountRepository;
    private final SellerApplicationMapper sellerApplicationMapper;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public SellerApplicationDetailsResponseDto getApplication(UUID sellerId){
        SellerProfile sellerProfile = sellerProfileRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Seller not found", sellerId));

        List<SellerDocument> sellerDocuments = sellerDocumentRepository.findAllBySellerIdOrderByUploadedAtDesc(sellerId);

        User sellerInfo = userRepository.findById(sellerId).orElseThrow(()-> AppException.notFound("Seller not found", sellerId));


        List<SellerPickupAddress> sellerPickupAddress = sellerPickupAddressRepository.findAllBySellerId(sellerId);



        SellerBankAccount sellerBankAccount = sellerBankAccountRepository.findBySellerId(sellerId).orElse(null);

        return sellerApplicationMapper.toDetailsDto(sellerProfile, sellerInfo, sellerDocuments, sellerPickupAddress, sellerBankAccount);
    }


    @Override
    @Transactional
    public SellerApplicationStatusResponseDto apply(SellerApplicationRequestDto request, UUID uid) {
        if(sellerProfileRepository.existsById(uid))  throw AppException.conflict("A seller application already exists for this account");

        var user = userRepository.findById(uid).orElseThrow(() -> AppException.notFound("User", uid));
        SellerProfile profile = SellerProfile.builder().user(user).shopName(request.shopName().trim())
                .businessType(request.businessType()).shopDescription(request.shopDescription().trim())
                .gstNumber(request.gstNumber().trim().toUpperCase()).panNumber(request.panNumber().trim().toUpperCase())
                .sellerStatus(SellerStatus.PENDING).build();

        SellerProfile saved = sellerProfileRepository.save(profile);

        return new SellerApplicationStatusResponseDto(saved.getSellerId(), saved.getShopName(), saved.getSellerStatus(), saved.getRejectionReason(), saved.getShopLogoStorageKey());
    }

    @Override
    public SellerApplicationStatusResponseDto status(UUID uid) {
        SellerProfile profile = sellerProfileRepository.findById(uid).orElseThrow(() -> AppException.notFound("Seller application", uid));

        return new SellerApplicationStatusResponseDto(profile.getSellerId(), profile.getShopName(), profile.getSellerStatus(), profile.getRejectionReason(), profile.getShopLogoStorageKey());
    }

    @Override
    @Transactional
    public SellerApplicationStatusResponseDto resubmit(SellerApplicationRequestDto request, UUID sellerId) {
        SellerProfile profile = sellerProfileRepository.findById(sellerId).orElseThrow(()-> AppException.notFound("Seller application", sellerId));

        if (profile.getSellerStatus() != SellerStatus.REJECTED) {
            throw AppException.conflict(
                    "Only rejected applications can be resubmitted"
            );
        }

        SellerDocument panDocument = sellerDocumentRepository.findBySellerIdAndDocumentType(sellerId, SellerDocumentType.PAN_CARD).orElseThrow(()-> AppException.conflict("Please upload your PAN document before resubmitting"));

        SellerDocument gstDocument = sellerDocumentRepository.findBySellerIdAndDocumentType(sellerId,SellerDocumentType.GST_CERTIFICATE).orElseThrow(()->AppException.conflict("Please upload your GST certificate before resubmitting"));

        if (panDocument.getStatus() == SellerDocumentStatus.REJECTED) {
            throw AppException.conflict(
                    "Please replace your rejected PAN document"
            );
        }

        if (gstDocument.getStatus() == SellerDocumentStatus.REJECTED) {
            throw AppException.conflict(
                    "Please replace your rejected GST certificate"
            );
        }

        boolean panChanged = profile.getPanNumber() == null || !profile.getPanNumber().equalsIgnoreCase(request.panNumber().trim());

        boolean gstChanged = profile.getGstNumber() == null|| !profile.getGstNumber().equalsIgnoreCase(request.gstNumber().trim());

        if (panChanged && panDocument.getStatus() == SellerDocumentStatus.VERIFIED) {
            throw AppException.conflict("Contact support to correct PAN details after document verification");
        }

        if (gstChanged && gstDocument.getStatus() == SellerDocumentStatus.VERIFIED) {
            throw AppException.conflict("Contact support to correct GST details after document verification");
        }

        profile.setShopName(request.shopName().trim());
        profile.setBusinessType(request.businessType());
        profile.setShopDescription(request.shopDescription().trim());

        profile.setGstNumber(request.gstNumber().trim().toUpperCase(Locale.ROOT));
        profile.setPanNumber(request.panNumber().trim().toUpperCase(Locale.ROOT));



        profile.setSellerStatus(SellerStatus.PENDING);
        profile.setRejectionReason(null);
        profile.setReviewedBy(null);
        profile.setReviewedAt(null);
        profile.setApprovedAt(null);

        SellerProfile saved = sellerProfileRepository.save(profile);

        return new SellerApplicationStatusResponseDto(saved.getSellerId(),saved.getShopName(),saved.getSellerStatus(),saved.getRejectionReason(),saved.getShopLogoStorageKey());

    }
}
