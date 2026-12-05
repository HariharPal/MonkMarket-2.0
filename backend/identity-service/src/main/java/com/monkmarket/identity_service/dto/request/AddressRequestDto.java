package com.monkmarket.identity_service.dto.request;

import com.monkmarket.identity_service.common.enums.AddressType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequestDto(
        AddressType addressType,

        @Size(max = 100)
        String fullName,

        @NotBlank(message = "Phone is required")
        String phone,

        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        String city,
        String state,

        @NotBlank(message = "Postal code is required")
        String postalCode,

        String country,

        boolean defaultAddress
) {}