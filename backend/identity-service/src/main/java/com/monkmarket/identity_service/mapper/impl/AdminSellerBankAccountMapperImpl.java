package com.monkmarket.identity_service.mapper.impl;

import com.monkmarket.identity_service.dto.response.AdminSellerBankAccountResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.mapper.AdminSellerBankAccountMapper;
import org.springframework.stereotype.Component;

@Component
public class AdminSellerBankAccountMapperImpl implements AdminSellerBankAccountMapper {
    public AdminSellerBankAccountResponseDto toDto(SellerBankAccount sellerBankAccount){
        String accountNumber = sellerBankAccount.getAccountNumber();
        String maskedAccountNumber = "*******" + accountNumber.substring(accountNumber.length()-3);
        return new AdminSellerBankAccountResponseDto(
                sellerBankAccount.getAccountId(),
                sellerBankAccount.getSellerId(),
                sellerBankAccount.getAccountHolderName(),
                maskedAccountNumber,
                sellerBankAccount.getIfscCode(),
                sellerBankAccount.getBankName(),
                sellerBankAccount.getVerificationStatus(),
sellerBankAccount.getReviewedAt(),

sellerBankAccount.getReviewedBy(),
                sellerBankAccount.getRejectionReason());
    }
}
