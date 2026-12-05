
package com.monkmarket.identity_service.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SellerPickupAddressRequestDto(

        @NotBlank
        @Size(max = 125)
        String fullName,

        @NotBlank
        @Size(max = 20)
        String phone,

        @NotBlank
        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        @Size(max = 100)
        String state,

        @NotBlank
        @Size(max = 10)
        String pincode,

        @Size(max = 100)
        String country,

        @Size(max = 255)
        String landmark,

        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        BigDecimal latitude,

        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        BigDecimal longitude,

        boolean isDefault

) {}
