package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.AdminSellerApplicationResponseDto;
import com.monkmarket.identity_service.dto.response.AdminSellerProfileResponseDto;
import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;
import com.monkmarket.identity_service.service.AdminSellerApplicationService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/sellers/applications")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSellerApplicationController {

    private final AdminSellerApplicationService adminSellerService;

    @GetMapping()
    public ApiResponse<Page<AdminSellerApplicationResponseDto>> getApplications(@RequestParam(required = false) SellerStatus status, Pageable pageable){
        return ApiResponseBuilder.success("Seller applications retrieved", adminSellerService.getApplications(status, pageable));
    }

    @GetMapping("/{sellerId}")
    public ApiResponse<AdminSellerProfileResponseDto> getApplication(@PathVariable UUID sellerId){
        return ApiResponseBuilder.success("Seller application retrieved", adminSellerService.getApplication(sellerId));
    }

    @PatchMapping("/{sellerId}/review")
    public ApiResponse<AdminSellerProfileResponseDto> reviewApplication(@PathVariable UUID sellerId, Authentication authentication) {
        UUID adminId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Seller application moved to under review", adminSellerService.reviewApplication(sellerId, adminId));
    }

    @PatchMapping("/{sellerId}/approve")
    public ApiResponse<AdminSellerApplicationResponseDto> approveApplication(@PathVariable UUID sellerId, Authentication authentication) {
        UUID adminId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Seller application is approved", adminSellerService.approveApplication(sellerId, adminId));
    }

    @PatchMapping("/{sellerId}/reject")
    public ApiResponse<AdminSellerApplicationResponseDto> rejectApplication(@PathVariable UUID sellerId, Authentication authentication, @Valid @RequestBody SellerRejectionRequestDto request) {
        UUID adminId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Seller application has been rejected", adminSellerService.rejectApplication(sellerId, adminId, request.reason()));
    }
}
