package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.dto.request.SellerBankAccountRequestDto;
import com.monkmarket.identity_service.dto.response.SellerBankAccountResponseDto;
import com.monkmarket.identity_service.service.SellerBankAccountService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/seller/bank-account")
@RequiredArgsConstructor
public class SellerBankAccountController {

    private final SellerBankAccountService sellerBankAccountService;

    @PostMapping
    public ApiResponse<SellerBankAccountResponseDto> submitBankDetails(Authentication authentication,@Valid @RequestBody SellerBankAccountRequestDto sellerBankAccountRequestDto){
        UUID sellerId = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Bank Account is registered", sellerBankAccountService.submitBankDetails(sellerBankAccountRequestDto, sellerId));

    }

    @GetMapping
    public ApiResponse<SellerBankAccountResponseDto> getBankDetails(Authentication authentication){
        UUID sellerId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Bank Account is retrived", sellerBankAccountService.getBankDetails(sellerId));
    }

    @PutMapping
    public ApiResponse<SellerBankAccountResponseDto> updateBankDetails(Authentication authentication, @Valid @RequestBody SellerBankAccountRequestDto sellerBankAccountRequestDto){
        UUID sellerId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Bank Account is registered", sellerBankAccountService.updateBankDetails(sellerId, sellerBankAccountRequestDto));
    }
}
