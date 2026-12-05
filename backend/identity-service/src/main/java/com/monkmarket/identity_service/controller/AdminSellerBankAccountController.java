package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.AdminSellerBankAccountResponseDto;
import com.monkmarket.identity_service.service.AdminSellerBankAccountService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping ("/api/v1/admin/sellers")
public class AdminSellerBankAccountController {

    private final AdminSellerBankAccountService adminSellerBankAccountService;

    @GetMapping("/{sellerId}/bank-account")
    public ApiResponse<AdminSellerBankAccountResponseDto> fetchBankAccount(@PathVariable UUID sellerId, Authentication authentication){
        UUID adminId = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Bank Account is Retrieved", adminSellerBankAccountService.fetchBankAccount(sellerId, adminId));
    }

    @PatchMapping("/bank-accounts/{accountId}/verify")
    public ApiResponse<AdminSellerBankAccountResponseDto> verifyBankAccount(@PathVariable UUID accountId, Authentication authentication){

        UUID adminId = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Bank account is verified", adminSellerBankAccountService.verifyBankAccount(accountId, adminId));
    }
    @PatchMapping("/bank-accounts/{accountId}/reject")
    public ApiResponse<AdminSellerBankAccountResponseDto> rejectBankAccount(@PathVariable UUID accountId, @Valid @RequestBody  SellerRejectionRequestDto request, Authentication authentication){

        UUID adminId = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Bank account is rejected", adminSellerBankAccountService.rejectBankAccount(accountId,request, adminId));
    }
}
