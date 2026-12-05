package com.monkmarket.identity_service.mapper;

import com.monkmarket.identity_service.dto.response.AdminSellerBankAccountResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;

public interface AdminSellerBankAccountMapper {
    public AdminSellerBankAccountResponseDto toDto(SellerBankAccount sellerBankAccount);
}
