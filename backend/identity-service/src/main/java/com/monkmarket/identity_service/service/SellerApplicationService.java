package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.request.SellerApplicationRequestDto;
import com.monkmarket.identity_service.dto.response.SellerApplicationDetailsResponseDto;
import com.monkmarket.identity_service.dto.response.SellerApplicationStatusResponseDto;
import com.monkmarket.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

public interface SellerApplicationService {
    public SellerApplicationStatusResponseDto apply( SellerApplicationRequestDto request, UUID uid);

    public SellerApplicationStatusResponseDto status(UUID uid);
    public SellerApplicationDetailsResponseDto getApplication(UUID sellerId);

    SellerApplicationStatusResponseDto resubmit(SellerApplicationRequestDto request, UUID sellerId);
}
