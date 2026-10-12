package com.monkmarket.identity_service.dto.response;

import java.util.UUID;

public record UserRegisterResponseDto(
        UUID userId,
        String email,
        String message
) {

}
