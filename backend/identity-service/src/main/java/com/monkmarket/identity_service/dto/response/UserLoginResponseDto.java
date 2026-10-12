package com.monkmarket.identity_service.dto.response;

import java.util.UUID;

public record UserLoginResponseDto(
        UUID userId,
        String email,
        String refreshToken,
        String accessToken,
        long expiresIn
) {

}
