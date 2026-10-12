package com.monkmarket.identity_service.dto.request;

import jakarta.validation.constraints.*;

public record UserCreateRequestDto(

        @NotBlank(message = "email is required")
        @Email(message = "invalid email address")
        String email,

        @Size(min=6, max = 26, message="password must be between 6 and 26 length")
        String password
) {}
