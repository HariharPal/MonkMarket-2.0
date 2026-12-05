package com.monkmarket.identity_service.mapper;

import com.monkmarket.identity_service.dto.request.SellerBankAccountRequestDto;
import com.monkmarket.identity_service.dto.response.SellerBankAccountResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;

import java.util.UUID;

public interface SellerBankAccountMapper {
   public SellerBankAccountResponseDto toDto(SellerBankAccount sellerBankAccount);
    public SellerBankAccount toEntity(SellerBankAccountRequestDto response, UUID sellerId);
    public boolean checkEquals(SellerBankAccount account, SellerBankAccountRequestDto request);
}
