package com.monkmarket.identity_service.dto.response;


import com.monkmarket.identity_service.common.enums.BankAccountStatus;

import java.time.Instant;
import java.util.UUID;

public record SellerBankAccountResponseDto(
        UUID accountId,
        UUID sellerId,
        String accountHolderName,
        String maskedAccountNumber,
        String ifscCode,
        String bankName,
        BankAccountStatus verificationStatus,
        Instant reviewedAt,
        String rejectionReason
) {
}
