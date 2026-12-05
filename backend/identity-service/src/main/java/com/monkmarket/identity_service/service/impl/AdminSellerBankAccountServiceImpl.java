package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.common.enums.BankAccountStatus;
import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.AdminSellerBankAccountResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.mapper.AdminSellerBankAccountMapper;
import com.monkmarket.identity_service.repository.RoleRepository;
import com.monkmarket.identity_service.repository.SellerBankAccountRepository;
import com.monkmarket.identity_service.service.AdminSellerBankAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminSellerBankAccountServiceImpl implements AdminSellerBankAccountService {
    private final RoleRepository roleRepository;
    private final SellerBankAccountRepository sellerBankAccountRepository;
    private final AdminSellerBankAccountMapper adminSellerBankAccountMapper;


    public AdminSellerBankAccountResponseDto fetchBankAccount(UUID sellerId, UUID adminId){
        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")) {
            throw AppException.forbidden("Admin access required");
        }

        SellerBankAccount sellerBankAccount = sellerBankAccountRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Bank Account does not exist ", sellerId));

        return adminSellerBankAccountMapper.toDto(sellerBankAccount);
    }

    @Transactional
    public AdminSellerBankAccountResponseDto verifyBankAccount(UUID accountId, UUID adminId){
        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")) {
            throw AppException.forbidden("Admin access required");
        }

        SellerBankAccount sellerBankAccount = sellerBankAccountRepository.findById(accountId).orElseThrow(()-> AppException.notFound("Bank Account does not exist ", accountId));

        if(sellerBankAccount.getVerificationStatus() != BankAccountStatus.PENDING){
            throw AppException.badRequest("Bank Account Status is not Pending");
        }

        Instant now = Instant.now();
        sellerBankAccount.setReviewedAt(now);
        sellerBankAccount.setVerificationStatus(BankAccountStatus.VERIFIED);
        sellerBankAccount.setReviewedBy(adminId);

        return adminSellerBankAccountMapper.toDto(sellerBankAccount);
    }

    @Transactional
    public AdminSellerBankAccountResponseDto rejectBankAccount(UUID accountId, SellerRejectionRequestDto request, UUID adminId){
        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")) {
            throw AppException.forbidden("Admin access required");
        }

        SellerBankAccount sellerBankAccount = sellerBankAccountRepository.findById(accountId).orElseThrow(()-> AppException.notFound("Bank Account does not exist ", accountId));

        if(sellerBankAccount.getVerificationStatus() != BankAccountStatus.PENDING){
            throw AppException.badRequest("Bank Account Status is not Pending");
        }

        Instant now = Instant.now();
        sellerBankAccount.setReviewedAt(now);
        sellerBankAccount.setVerificationStatus(BankAccountStatus.REJECTED);
        sellerBankAccount.setReviewedBy(adminId);
        sellerBankAccount.setRejectionReason(request.reason().trim());

        return adminSellerBankAccountMapper.toDto(sellerBankAccount);
    }


}

