package com.monkmarket.api_gateway.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties (
    @NotBlank
    @Size(min=32,  message = "JWT secret must be at least 32 characters")
    String secret,

    @NotBlank
    String issuer
){}
