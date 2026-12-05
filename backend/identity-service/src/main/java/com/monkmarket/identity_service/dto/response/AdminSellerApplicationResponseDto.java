
package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.BusinessType;
import com.monkmarket.identity_service.common.enums.SellerStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record AdminSellerApplicationResponseDto (

        UUID sellerId,

        String shopName,
        BusinessType businessType,
        String shopDescription,

        String maskedGstNumber,
        String maskedPanNumber,

        SellerStatus status,
        String rejectionReason,

        UUID reviewedBy,
        LocalDateTime appliedAt,
        LocalDateTime reviewedAt,
        LocalDateTime approvedAt

) {}
