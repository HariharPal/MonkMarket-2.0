package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.BankAccountStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminSellerBankAccountResponseDto(
        UUID accountId,
        UUID sellerId,
        String accountHolderName,
        String maskedAccountNumber,
        String ifscCode,
        String bankName,
        BankAccountStatus bankAccountStatus,
        Instant reviewedAt,
        UUID reviewedBy,
        String rejectionReason
) { }
