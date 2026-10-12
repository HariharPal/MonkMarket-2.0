package com.monkmarket.identity_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserLoginRequestDto(
        @NotBlank(message = "email is required")
        @Email(message = "invalid email address")
        String email,

        @NotBlank(message = "password is required")
        @Size(min=6, max = 26, message="password must be between 6 and 26 length")
        String password
) {}
