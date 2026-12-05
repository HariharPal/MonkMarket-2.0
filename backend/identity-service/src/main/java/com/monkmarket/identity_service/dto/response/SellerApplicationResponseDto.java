package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.BusinessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SellerApplicationResponseDto (
        UUID sellerId,
        String shopName,
        BusinessType businessType,
        String shopDescription,
        String gstNumber,
        String panNumber
){

}
