package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.AddressType;

import java.util.UUID;

public record AddressResponseDto(
        UUID addressId,
        AddressType addressType,
        String fullName,
        String phone,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country,
        boolean defaultAddress
) {}