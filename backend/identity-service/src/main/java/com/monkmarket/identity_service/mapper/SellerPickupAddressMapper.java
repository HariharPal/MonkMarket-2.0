package com.monkmarket.identity_service.mapper;

import com.monkmarket.identity_service.dto.request.SellerPickupAddressRequestDto;
import com.monkmarket.identity_service.dto.response.SellerPickupAddressResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;

public interface SellerPickupAddressMapper {
    public SellerPickupAddressResponseDto toDto(SellerPickupAddress pickupAddress);
    public SellerPickupAddress requestToEntity(SellerPickupAddress address, SellerPickupAddressRequestDto request);
}
