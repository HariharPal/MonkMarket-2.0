package com.monkmarket.identity_service.dto.response;
import java.time.Instant;
public record UploadLinkResponseDto(String key, String uploadUrl, Instant expiresAt, String requiredContentType) { }
