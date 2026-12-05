package com.monkmarket.identity_service.mapper;

import com.monkmarket.identity_service.dto.response.AdminSellerBankAccountResponseDto;
import com.monkmarket.identity_service.dto.response.AdminSellerProfileResponseDto;
import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;
import com.monkmarket.identity_service.dto.response.SellerPickupAddressResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.entity.user.User;

import java.util.List;

public interface AdminSellerProfileMapper {

    public AdminSellerProfileResponseDto toDto(
            SellerProfile profile,
            User user,
            List<SellerDocumentResponseDto> documents,
            AdminSellerBankAccountResponseDto bankAccount,
            List<SellerPickupAddressResponseDto> pickupAddresses
    );
}
