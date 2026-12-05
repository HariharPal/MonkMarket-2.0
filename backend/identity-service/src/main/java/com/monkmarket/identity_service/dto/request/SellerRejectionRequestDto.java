
package com.monkmarket.identity_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SellerRejectionRequestDto(

        @NotBlank(message = "Rejection reason is required")
        @Size(min = 10, max = 1000,
                message = "Rejection reason must be between 10 and 1000 characters")
        String reason

) {}
