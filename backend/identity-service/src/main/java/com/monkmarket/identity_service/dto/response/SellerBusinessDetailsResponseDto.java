package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.BusinessType;

public record SellerBusinessDetailsResponseDto(
        String shopName,
        BusinessType businessType,
        String shopDescription,
        String shopLogoUrl,
        String gstNumber,
        String panNumber
) {}