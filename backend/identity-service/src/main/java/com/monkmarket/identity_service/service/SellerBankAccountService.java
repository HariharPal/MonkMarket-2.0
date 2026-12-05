package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.request.SellerBankAccountRequestDto;
import com.monkmarket.identity_service.dto.response.SellerBankAccountResponseDto;

import java.util.UUID;

public interface SellerBankAccountService {
    public SellerBankAccountResponseDto submitBankDetails(SellerBankAccountRequestDto sellerBankAccountRequestDto, UUID sellerId);

    public SellerBankAccountResponseDto getBankDetails( UUID sellerId);
    public SellerBankAccountResponseDto updateBankDetails(UUID sellerId, SellerBankAccountRequestDto request);
}
