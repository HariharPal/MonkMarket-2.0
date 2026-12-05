package com.monkmarket.identity_service.dto.request;

import com.monkmarket.identity_service.common.enums.SellerDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConfirmUploadRequestDto(@NotBlank String key, SellerDocumentType documentType) { }
