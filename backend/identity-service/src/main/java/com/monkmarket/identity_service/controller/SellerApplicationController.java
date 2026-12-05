package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.dto.request.SellerApplicationRequestDto;
import com.monkmarket.identity_service.dto.response.SellerApplicationDetailsResponseDto;
import com.monkmarket.identity_service.dto.response.SellerApplicationStatusResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.repository.SellerProfileRepository;
import com.monkmarket.identity_service.repository.UserRepository;
import com.monkmarket.identity_service.service.SellerApplicationService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/seller")
@RequiredArgsConstructor
public class SellerApplicationController {
    private final SellerProfileRepository sellerProfiles;
    private final UserRepository users;

    private final SellerApplicationService sellerApplicationService;

    @GetMapping("/application")
    public ApiResponse<SellerApplicationDetailsResponseDto> getApplication(Authentication authentication){
        UUID sellerId = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Seller Application Detailed Information is retrieved", sellerApplicationService.getApplication(sellerId));

    }

    @PostMapping("/application")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SellerApplicationStatusResponseDto> apply(@Valid @RequestBody SellerApplicationRequestDto request, Authentication authentication){
        return ApiResponseBuilder.created("Seller application submitted", sellerApplicationService.apply(request, UUID.fromString(authentication.getName())));
    }

    @GetMapping("/status")
    public ApiResponse<SellerApplicationStatusResponseDto> status(Authentication authentication) {

        return ApiResponseBuilder.success("Seller application status", sellerApplicationService.status(UUID.fromString(authentication.getName())));
    }

    @PostMapping("/application/resubmit")
    public ApiResponse<SellerApplicationStatusResponseDto> resubmit(@Valid @RequestBody SellerApplicationRequestDto request, Authentication authentication) {
        UUID sellerId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Seller application resubmitted successfully", sellerApplicationService.resubmit(request, sellerId));
    }



}
