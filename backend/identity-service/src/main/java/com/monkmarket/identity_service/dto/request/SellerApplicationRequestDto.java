package com.monkmarket.identity_service.dto.request;

import com.monkmarket.identity_service.common.enums.BusinessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SellerApplicationRequestDto (

        @NotBlank(message="Shop name must not be blank.")
        @Size(max = 150, message = "Shop name is too long")
        String shopName,

        @NotNull(message="Business type is required.")
        BusinessType businessType,

        @NotBlank(message="Shop description must not be blank.")
        @Size(max = 700, message = "Shop description is too long")
        String shopDescription,

        @NotBlank(message="GST number must not be blank.")
        @Size(min=15,  max = 15, message = "GST number is too long")
        String gstNumber,

        @NotBlank(message="PAN number must not be blank.")
        @Size(min=10, max = 10, message = "PAN number is too long")
        String panNumber
){

}
