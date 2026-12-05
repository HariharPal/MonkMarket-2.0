package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.dto.request.AddressRequestDto;
import com.monkmarket.identity_service.dto.request.UpdateProfileRequestDto;
import com.monkmarket.identity_service.dto.response.AddressResponseDto;
import com.monkmarket.identity_service.dto.response.UserProfileResponseDto;
import com.monkmarket.identity_service.service.UserService;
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
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserProfileResponseDto> getProfile(
            Authentication authentication) {
        UUID uid = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Profile fetched",
                userService.getProfile(uid));
    }

    @PatchMapping("/me")
    public ApiResponse<UserProfileResponseDto> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequestDto request) {
        UUID uid = UUID.fromString(authentication.getName());
        return ApiResponseBuilder.success("Profile updated",
                userService.updateProfile(uid, request));
    }

    @GetMapping("/me/addresses")
    public ApiResponse<List<AddressResponseDto>> getAddresses(
            Authentication authentication) {
        UUID uid = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Addresses fetched",
                userService.getAddresses(uid));
    }

    @PostMapping("/me/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AddressResponseDto> addAddress(
            Authentication authentication,
            @Valid @RequestBody AddressRequestDto request) {
        UUID uid = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.created("Address added",
                userService.addAddress(uid, request));
    }

    @PutMapping("/me/addresses/{addressId}")
    public ApiResponse<AddressResponseDto> updateAddress(
            Authentication authentication,
            @PathVariable UUID addressId,
            @Valid @RequestBody AddressRequestDto request) {
        UUID uid = UUID.fromString(authentication.getName());

        return ApiResponseBuilder.success("Address updated",
                userService.updateAddress(uid, addressId, request));
    }

    @DeleteMapping("/me/addresses/{addressId}")
    public ApiResponse<Void> deleteAddress(
            Authentication authentication,
            @PathVariable UUID addressId) {
        UUID uid = UUID.fromString(authentication.getName());

        userService.deleteAddress(uid, addressId);
        return ApiResponseBuilder.success("Address deleted", null);
    }

    @PatchMapping("/me/addresses/{addressId}/default")
    public ApiResponse<Void> setDefaultAddress(
            Authentication authentication,
            @PathVariable UUID addressId) {
        UUID uid = UUID.fromString(authentication.getName());

        userService.setDefaultAddress(uid, addressId);
        return ApiResponseBuilder.success("Default address updated", null);
    }

    // Wire up the orphaned logoutAll here
    @DeleteMapping("/me/sessions")
    public ApiResponse<Void> logoutAll(
            Authentication authentication) {
        UUID uid = UUID.fromString(authentication.getName());

        userService.logoutAll(uid);
        return ApiResponseBuilder.success("All sessions revoked", null);
    }
}