package com.monkmarket.identity_service.dto.request;

import jakarta.validation.constraints.*;

public record UserRegisterRequestDto(

        @NotBlank(message = "email is required")
        @Email(message = "invalid email address")
        @Size(max = 254, message = "email is too long")
        String email,

        @NotBlank(message = "password is required")
        @Size(min=6, max = 26, message="password must be between 6 and 26 length")
        String password,

        @Size(max = 40, message = "first name is too long")
        String firstName,

        @Size(max=40, message="last name is too long")
        String lastName

) {}
