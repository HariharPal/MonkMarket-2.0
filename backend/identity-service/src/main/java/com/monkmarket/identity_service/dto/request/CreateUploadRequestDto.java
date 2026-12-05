package com.monkmarket.identity_service.dto.request;

import com.monkmarket.identity_service.common.enums.Purpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateUploadRequestDto(@NotNull Purpose purpose,
                                  @NotBlank String contentType,
                                  @Positive long sizeBytes) { }
