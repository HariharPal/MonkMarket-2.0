package com.monkmarket.identity_service.dto.request;

import com.monkmarket.identity_service.common.enums.Gender;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProfileRequestDto(
        @Size(max = 40, message = "First name is too long")
        String firstName,

        @Size(max = 40, message = "Last name is too long")
        String lastName,

        LocalDate dateOfBirth,

        Gender gender
) {}