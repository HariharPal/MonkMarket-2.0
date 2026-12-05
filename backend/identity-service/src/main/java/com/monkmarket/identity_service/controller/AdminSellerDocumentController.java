package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;
import com.monkmarket.identity_service.service.AdminSellerDocumentService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/documents")
public class AdminSellerDocumentController {

    private final AdminSellerDocumentService adminSellerDocumentService;

    @PatchMapping("/{documentId}/verify")
    public ApiResponse<SellerDocumentResponseDto> verifyDocument(@PathVariable UUID documentId, Authentication authentication) {
        UUID adminId = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Seller document is verified", adminSellerDocumentService.verifyDocument(documentId, adminId));
    }
    @PatchMapping("/{documentId}/reject")
    public ApiResponse<SellerDocumentResponseDto> rejectDocument(@PathVariable UUID documentId, @RequestBody @Valid SellerRejectionRequestDto request, Authentication authentication){
        UUID adminId = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Seller document is rejected", adminSellerDocumentService.rejectDocument(documentId, request, adminId));
    }
}
