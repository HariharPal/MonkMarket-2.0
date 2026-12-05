package com.monkmarket.identity_service.mapper.impl;

import com.monkmarket.identity_service.common.enums.BankAccountStatus;
import com.monkmarket.identity_service.dto.request.SellerBankAccountRequestDto;
import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.SellerBankAccountResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.mapper.SellerBankAccountMapper;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class SellerBankAccountMapperImpl implements SellerBankAccountMapper {

    public SellerBankAccountResponseDto toDto(SellerBankAccount sellerBankAccount){

        String accountNumber = sellerBankAccount.getAccountNumber();
        String maskedAccountNumber = "*******" + accountNumber.substring(accountNumber.length()-3);

        return new SellerBankAccountResponseDto(sellerBankAccount.getAccountId(), sellerBankAccount.getSellerId(), sellerBankAccount.getAccountHolderName(), maskedAccountNumber, sellerBankAccount.getIfscCode(), sellerBankAccount.getBankName(), sellerBankAccount.getVerificationStatus(), sellerBankAccount.getReviewedAt(), sellerBankAccount.getRejectionReason());
    }

    public SellerBankAccount toEntity(SellerBankAccountRequestDto response, UUID sellerId){
        SellerBankAccount account = new SellerBankAccount();

        account.setSellerId(sellerId);
        account.setAccountHolderName(response.accountHolderName());
        account.setAccountNumber(response.accountNumber());
        account.setIfscCode(response.ifscCode());
        account.setBankName(response.bankName());
        account.setVerificationStatus(BankAccountStatus.PENDING);

        return account;
    }

    public boolean checkEquals(SellerBankAccount account, SellerBankAccountRequestDto request){
        return account.getAccountNumber().equals(request.accountNumber()) && account.getAccountHolderName().equals(request.accountHolderName()) && Objects.equals(account.getBankName(), request.bankName()) && account.getIfscCode().equals(request.ifscCode());
    }
}
