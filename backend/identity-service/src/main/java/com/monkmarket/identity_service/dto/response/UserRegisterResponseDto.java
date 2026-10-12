package com.monkmarket.identity_service.dto.response;

import java.util.UUID;

public record UserCreateResponseDto(
        UUID userId,
        String email,
        String message
) {

}
