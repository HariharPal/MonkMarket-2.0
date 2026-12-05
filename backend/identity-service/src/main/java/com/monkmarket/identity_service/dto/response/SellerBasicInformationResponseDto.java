package com.monkmarket.identity_service.dto.response;

import java.util.UUID;

public record SellerBasicInformationResponseDto (
    UUID sellerId,
    String firstName,
    String lastName,
    String email,
    String phoneNumber,
    String profileImageUrl
) {}