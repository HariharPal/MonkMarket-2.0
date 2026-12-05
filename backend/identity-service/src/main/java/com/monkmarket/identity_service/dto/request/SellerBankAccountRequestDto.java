package com.monkmarket.identity_service.dto.request;

import com.monkmarket.identity_service.common.enums.BankAccountStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record SellerBankAccountRequestDto(
        @NotBlank
        @Size(max = 100)
        String accountHolderName,
        @NotBlank
        String accountNumber,
        @NotBlank
        String ifscCode,
        @Size(max = 100)
        String bankName
) {
}
