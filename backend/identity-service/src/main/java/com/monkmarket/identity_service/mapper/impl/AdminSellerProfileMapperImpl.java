package com.monkmarket.identity_service.mapper.impl;

import com.monkmarket.identity_service.dto.response.AdminSellerBankAccountResponseDto;
import com.monkmarket.identity_service.dto.response.AdminSellerProfileResponseDto;
import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;
import com.monkmarket.identity_service.dto.response.SellerPickupAddressResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.entity.user.User;
import com.monkmarket.identity_service.mapper.AdminSellerProfileMapper;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class AdminSellerProfileMapperImpl implements AdminSellerProfileMapper {

    public AdminSellerProfileResponseDto toDto(SellerProfile profile, User user, List<SellerDocumentResponseDto> documents, AdminSellerBankAccountResponseDto bankAccount, List<SellerPickupAddressResponseDto> pickupAddresses) {
        String sellerFullName = user.getFirstName() + " " + user.getLastName();
        return new AdminSellerProfileResponseDto(
                profile.getSellerId(),
                sellerFullName,
                user.getEmail(),
                user.getPhoneNumber(),
                profile.getShopName(),
                profile.getBusinessType(),
                profile.getShopDescription(),
                profile.getGstNumber(),
                profile.getPanNumber(),
                bankAccount,
                pickupAddresses,
                documents,
                profile.getSellerStatus(),
                profile.getRejectionReason(),
                profile.getReviewedBy(),
                profile.getAppliedAt(),
                profile.getReviewedAt(),
                profile.getApprovedAt()
        );
    }

}
