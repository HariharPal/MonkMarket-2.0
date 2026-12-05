package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.request.AddressRequestDto;
import com.monkmarket.identity_service.dto.request.UpdateProfileRequestDto;
import com.monkmarket.identity_service.dto.response.AddressResponseDto;
import com.monkmarket.identity_service.dto.response.UserProfileResponseDto;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserProfileResponseDto getProfile(UUID userId);
    UserProfileResponseDto updateProfile(UUID userId, UpdateProfileRequestDto request);
    List<AddressResponseDto> getAddresses(UUID userId);
    AddressResponseDto addAddress(UUID userId, AddressRequestDto request);
    AddressResponseDto updateAddress(UUID userId, UUID addressId, AddressRequestDto request);
    void deleteAddress(UUID userId, UUID addressId);
    void setDefaultAddress(UUID userId, UUID addressId);
    void logoutAll(UUID userId);
}