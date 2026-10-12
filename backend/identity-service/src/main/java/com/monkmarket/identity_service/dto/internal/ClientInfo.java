package com.monkmarket.identity_service.dto.internal;

public record ClientInfo(
        String ipAddress,
        String userAgent
) {
}
