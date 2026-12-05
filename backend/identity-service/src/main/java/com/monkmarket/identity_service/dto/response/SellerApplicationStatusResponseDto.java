package com.monkmarket.identity_service.dto.response;
import com.monkmarket.identity_service.common.enums.SellerStatus;
import java.util.UUID;
public record SellerApplicationStatusResponseDto(UUID sellerId, String shopName, SellerStatus status, String rejectionReason, String shopLogoStorageKey) { }
