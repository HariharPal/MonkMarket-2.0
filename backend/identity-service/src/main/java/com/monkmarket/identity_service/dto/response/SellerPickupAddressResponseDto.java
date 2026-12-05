package com.monkmarket.identity_service.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record SellerPickupAddressResponseDto(
        UUID addressId,
        String fullName,
        String phone,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String pincode,
        String country,
        String landmark,
        BigDecimal latitude,
        BigDecimal longitude,
        boolean isDefault
) {
}
