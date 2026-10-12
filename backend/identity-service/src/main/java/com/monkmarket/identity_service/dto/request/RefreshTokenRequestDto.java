package com.monkmarket.identity_service.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDto (
        @NotBlank(message="refresh token is required")
        String refreshToken
){
}
