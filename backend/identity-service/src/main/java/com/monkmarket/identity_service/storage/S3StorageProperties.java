package com.monkmarket.identity_service.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.NotBlank;

@ConfigurationProperties(prefix = "app.storage")
@Validated
public record S3StorageProperties(
        @NotBlank String region,
        @NotBlank String publicBucket,
        @NotBlank String privateBucket,
        String accessKey,
        String secretKey,
        String publicBaseUrl,
        long uploadLinkMinutes,
        long downloadLinkMinutes
) { }
