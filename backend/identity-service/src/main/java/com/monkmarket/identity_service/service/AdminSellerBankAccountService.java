package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.AdminSellerBankAccountResponseDto;
import com.monkmarket.response.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

public interface AdminSellerBankAccountService {

    public AdminSellerBankAccountResponseDto fetchBankAccount(UUID sellerId, UUID adminId);

    public AdminSellerBankAccountResponseDto verifyBankAccount(UUID sellerId, UUID adminId);

    public AdminSellerBankAccountResponseDto rejectBankAccount(UUID accountId, SellerRejectionRequestDto request, UUID adminId);

}
