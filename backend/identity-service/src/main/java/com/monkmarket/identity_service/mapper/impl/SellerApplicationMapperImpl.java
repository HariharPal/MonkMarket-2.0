package com.monkmarket.identity_service.mapper.impl;

import com.monkmarket.identity_service.dto.response.*;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.entity.user.User;
import com.monkmarket.identity_service.mapper.SellerApplicationMapper;
import com.monkmarket.identity_service.mapper.SellerBankAccountMapper;
import com.monkmarket.identity_service.mapper.SellerDocumentMapper;
import com.monkmarket.identity_service.mapper.SellerPickupAddressMapper;
import com.monkmarket.identity_service.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SellerApplicationMapperImpl implements SellerApplicationMapper {
    private final UploadService uploadService;
    private final SellerDocumentMapper sellerDocumentMapper;
    private final SellerPickupAddressMapper sellerPickupAddressMapper;
    private final SellerBankAccountMapper sellerBankAccountMapper;


    public SellerApplicationDetailsResponseDto toDetailsDto(SellerProfile profile, User user, List<SellerDocument> documents, List<SellerPickupAddress> pickupAddress, SellerBankAccount bankAccount){
        SellerBasicInformationResponseDto basicInfo = new SellerBasicInformationResponseDto(user.getUserId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getPhoneNumber(), user.getProfileImageUrl());

        SellerBusinessDetailsResponseDto businessDetails = new SellerBusinessDetailsResponseDto(profile.getShopName(), profile.getBusinessType(), profile.getShopDescription(),  profile.getShopLogoStorageKey() == null ? null : uploadService.downloadLink(profile.getSellerId(), profile.getShopLogoStorageKey()), profile.getGstNumber(), profile.getPanNumber());

        List<SellerDocumentResponseDto> documentResponse = documents.stream().map(sellerDocumentMapper::toDto).toList();

        List<SellerPickupAddressResponseDto> pickupAddressResponse = pickupAddress.stream().map(sellerPickupAddressMapper::toDto).toList();

        SellerBankAccountResponseDto bankAccountResponse = bankAccount == null ? null :  sellerBankAccountMapper.toDto(bankAccount);

        SellerApplicationMetadataResponseDto sellerMetadata = new SellerApplicationMetadataResponseDto(profile.getSellerStatus(), profile.getRejectionReason(), profile.getAppliedAt(), profile.getReviewedAt(), profile.getApprovedAt());


        return new SellerApplicationDetailsResponseDto(basicInfo, businessDetails, documentResponse, pickupAddressResponse, bankAccountResponse, sellerMetadata);
    }
}
