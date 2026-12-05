package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.SellerDocumentStatus;
import com.monkmarket.identity_service.common.enums.SellerDocumentType;

import java.time.Instant;
import java.util.UUID;

public record SellerDocumentResponseDto(
        UUID documentId,
        SellerDocumentType documentType,
        SellerDocumentStatus status,
        String rejectionReason,
        String downloadUrl,
        UUID reviewedBy,
        Instant reviewedAt,
        Instant uploadedAt
) {}