package com.monkmarket.identity_service.dto.response;

import com.monkmarket.identity_service.common.enums.Gender;
import com.monkmarket.identity_service.common.enums.Status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserProfileResponseDto(
        UUID userId,
        String email,
        boolean emailVerified,
        String firstName,
        String lastName,
        String phoneNumber,
        boolean phoneVerified,
        LocalDate dateOfBirth,
        Gender gender,
        String profileImageUrl,
        Status status,
        List<String> roles,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt
) {}