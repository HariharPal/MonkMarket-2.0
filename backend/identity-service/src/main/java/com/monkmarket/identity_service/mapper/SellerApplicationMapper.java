package com.monkmarket.identity_service.mapper;

import com.monkmarket.identity_service.dto.response.SellerApplicationDetailsResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.entity.user.User;

import java.util.List;

public interface SellerApplicationMapper {
    public SellerApplicationDetailsResponseDto toDetailsDto(SellerProfile profile, User user, List<SellerDocument> documents, List<SellerPickupAddress> pickupAddress, SellerBankAccount bankAccount);
}
