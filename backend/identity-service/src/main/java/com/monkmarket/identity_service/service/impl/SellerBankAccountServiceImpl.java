package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.common.enums.BankAccountStatus;
import com.monkmarket.identity_service.dto.request.SellerBankAccountRequestDto;
import com.monkmarket.identity_service.dto.response.SellerBankAccountResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.mapper.SellerBankAccountMapper;
import com.monkmarket.identity_service.repository.SellerBankAccountRepository;

import com.monkmarket.identity_service.service.SellerBankAccountService;
import com.monkmarket.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SellerBankAccountServiceImpl implements SellerBankAccountService {

    private final SellerBankAccountRepository sellerBankAccountRepository;
    private final SellerBankAccountMapper sellerBankAccountMapper;

    @Transactional
    public SellerBankAccountResponseDto submitBankDetails(SellerBankAccountRequestDto sellerBankAccountRequestDto, UUID sellerId){

        if(sellerBankAccountRepository.existsBySellerId(sellerId)){
            throw AppException.badRequest("Bank Account already exists");
        }

        SellerBankAccount bankAccount = sellerBankAccountMapper.toEntity(sellerBankAccountRequestDto, sellerId);



        sellerBankAccountRepository.save(bankAccount);
        return sellerBankAccountMapper.toDto(bankAccount);
    }

    public SellerBankAccountResponseDto getBankDetails( UUID sellerId){

        SellerBankAccount bankAccount =sellerBankAccountRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Bank Account not found for seller", sellerId));

        return sellerBankAccountMapper.toDto(bankAccount);
    }

    @Transactional
    public SellerBankAccountResponseDto updateBankDetails(UUID sellerId, SellerBankAccountRequestDto request){

        SellerBankAccount account = sellerBankAccountRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Bank Account not found", sellerId));

        if(sellerBankAccountMapper.checkEquals(account, request)){
            return sellerBankAccountMapper.toDto(account);
        }

        account.setIfscCode(request.ifscCode());
        account.setBankName(request.bankName());
        account.setAccountNumber(request.accountNumber());
        account.setAccountHolderName(request.accountHolderName());
        account.setVerificationStatus(BankAccountStatus.PENDING);
        account.setReviewedBy(null);
        account.setReviewedAt(null);
        account.setRejectionReason(null);

        sellerBankAccountRepository.save(account);

        return sellerBankAccountMapper.toDto(account);
    }
}
