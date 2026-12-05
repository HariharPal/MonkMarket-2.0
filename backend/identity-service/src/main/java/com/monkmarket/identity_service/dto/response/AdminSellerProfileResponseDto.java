package com.monkmarket.identity_service.dto.response;


import com.monkmarket.identity_service.common.enums.BusinessType;
import com.monkmarket.identity_service.common.enums.SellerStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AdminSellerProfileResponseDto(
        UUID sellerId,

        String sellerName,
        String email,
        String phoneNumber,


        String shopName,
        BusinessType businessType,
        String shopDescription,

        String gstNumber,
        String panNumber,
        AdminSellerBankAccountResponseDto bankAccount,
        List<SellerPickupAddressResponseDto> pickupAddresses,

        List<SellerDocumentResponseDto> documents,

        SellerStatus status,
        String rejectionReason,

        UUID reviewedBy,
        LocalDateTime appliedAt,
        LocalDateTime reviewedAt,
        LocalDateTime approvedAt
) {
}
