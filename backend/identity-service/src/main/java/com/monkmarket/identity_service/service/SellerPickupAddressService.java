
package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.request.SellerPickupAddressRequestDto;
import com.monkmarket.identity_service.dto.response.SellerPickupAddressResponseDto;

import java.util.List;
import java.util.UUID;

public interface SellerPickupAddressService {

    List<SellerPickupAddressResponseDto> getPickupAddresses(UUID sellerId);

    SellerPickupAddressResponseDto getPickupAddress(UUID sellerId, UUID addressId);

    SellerPickupAddressResponseDto createPickupAddress(SellerPickupAddressRequestDto request, UUID sellerId);

    SellerPickupAddressResponseDto updatePickupAddress(UUID addressId, SellerPickupAddressRequestDto request, UUID sellerId);

    void deletePickupAddress(UUID addressId, UUID sellerId);
}
