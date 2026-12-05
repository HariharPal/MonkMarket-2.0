package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.SellerStatus;

import java.time.LocalDateTime;

public record SellerApplicationMetadataResponseDto(
        SellerStatus status,
        String rejectionReason,
        LocalDateTime appliedAt,
        LocalDateTime reviewedAt,
        LocalDateTime approvedAt
) {}