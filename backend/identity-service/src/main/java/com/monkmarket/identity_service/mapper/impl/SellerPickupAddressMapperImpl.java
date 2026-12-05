package com.monkmarket.identity_service.mapper.impl;

import com.monkmarket.identity_service.dto.request.SellerPickupAddressRequestDto;
import com.monkmarket.identity_service.dto.response.SellerPickupAddressResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;
import com.monkmarket.identity_service.mapper.SellerPickupAddressMapper;
import org.springframework.stereotype.Component;

@Component
public class SellerPickupAddressMapperImpl implements SellerPickupAddressMapper {
    public SellerPickupAddressResponseDto toDto(SellerPickupAddress pickupAddress){
        return new SellerPickupAddressResponseDto(pickupAddress.getAddressId(), pickupAddress.getFullName(), pickupAddress.getPhone(), pickupAddress.getAddressLine1(), pickupAddress.getAddressLine2(), pickupAddress.getCity(), pickupAddress.getState(), pickupAddress.getPincode(), pickupAddress.getCountry(), pickupAddress.getLandmark(), pickupAddress.getLatitude(), pickupAddress.getLongitude(), pickupAddress.isDefault());
    }

    @Override
    public SellerPickupAddress requestToEntity(SellerPickupAddress address, SellerPickupAddressRequestDto request) {

        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPincode(request.pincode());
        address.setCountry(request.country() == null || request.country().isBlank()  ? "India" : request.country().trim());
        address.setLandmark(request.landmark());
        address.setLongitude(request.longitude());
        address.setLatitude(request.latitude());
        address.setDefault(request.isDefault());

        return address;
    }


}
