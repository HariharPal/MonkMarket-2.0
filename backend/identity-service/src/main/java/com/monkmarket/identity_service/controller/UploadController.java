package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.dto.request.ConfirmUploadRequestDto;
import com.monkmarket.identity_service.dto.request.CreateUploadRequestDto;
import com.monkmarket.identity_service.dto.response.UploadCommitResponseDto;

import com.monkmarket.identity_service.dto.response.UploadLinkResponseDto;
import com.monkmarket.identity_service.service.UploadService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/uploads")
@RequiredArgsConstructor
public class UploadController {
    private final UploadService uploadService;

    @PostMapping("/links")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UploadLinkResponseDto> createLink(@Valid @RequestBody CreateUploadRequestDto request, Authentication authentication) {
        return ApiResponseBuilder.created("Upload link created", uploadService.create(UUID.fromString(authentication.getName()), request));
    }

    @PostMapping("/confirm")
    public ApiResponse<UploadCommitResponseDto> confirm(@Valid @RequestBody ConfirmUploadRequestDto request, Authentication authentication) {
        return ApiResponseBuilder.success("Upload committed", uploadService.confirm(UUID.fromString(authentication.getName()), request.key(), request.documentType()));
    }

    @GetMapping("/download")
    public ApiResponse<String> download(@RequestParam String key, Authentication authentication) {
        return ApiResponseBuilder.success("Download link created", uploadService.downloadLink(UUID.fromString(authentication.getName()), key));
    }
}
