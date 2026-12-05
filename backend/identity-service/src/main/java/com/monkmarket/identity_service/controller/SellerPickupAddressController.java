package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.dto.request.SellerPickupAddressRequestDto;
import com.monkmarket.identity_service.dto.response.SellerPickupAddressResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;
import com.monkmarket.identity_service.repository.SellerPickupAddressRepository;
import com.monkmarket.identity_service.service.SellerPickupAddressService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/seller/pickup-addresses")
public class SellerPickupAddressController {

    private final SellerPickupAddressService sellerPickupAddressService;
    private final SellerPickupAddressRepository sellerPickupAddressRepository;

    @GetMapping
    public ApiResponse<List<SellerPickupAddressResponseDto>> getAddresses(Authentication authentication){
        UUID sellerId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Pickup addresses retrieved",sellerPickupAddressService.getPickupAddresses(sellerId));
    }

    @GetMapping("/{addressId}")
    public ApiResponse<SellerPickupAddressResponseDto> getAddress(@PathVariable UUID addressId,Authentication authentication){
        UUID sellerId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Pickup address retrieved", sellerPickupAddressService.getPickupAddress(sellerId, addressId));

    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SellerPickupAddressResponseDto> createAddress(@Valid @RequestBody SellerPickupAddressRequestDto request, Authentication authentication){
        UUID sellerId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.created("Pickup address created",sellerPickupAddressService.createPickupAddress(request, sellerId));
    }

    @PutMapping("/{addressId}")
    public ApiResponse<SellerPickupAddressResponseDto> updateAddress(@PathVariable UUID addressId, @Valid @RequestBody SellerPickupAddressRequestDto request,Authentication authentication){
        UUID sellerId = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Pickup address updated",sellerPickupAddressService.updatePickupAddress(addressId, request, sellerId));
    }

    @DeleteMapping("/{addressId}")
    public ApiResponse<Void> deleteAddress(@PathVariable UUID addressId, Authentication authentication){
        UUID sellerId = UUID.fromString(authentication.getName());

        sellerPickupAddressService.deletePickupAddress(addressId, sellerId);
        return ApiResponseBuilder.success("Pickup address deleted",null);

    }

}
