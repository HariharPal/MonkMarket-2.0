package com.monkmarket.identity_service.controller;

import com.monkmarket.identity_service.dto.internal.ClientInfo;
import com.monkmarket.identity_service.dto.request.RefreshTokenRequestDto;
import com.monkmarket.identity_service.dto.request.UserRegisterRequestDto;
import com.monkmarket.identity_service.dto.request.UserLoginRequestDto;
import com.monkmarket.identity_service.dto.response.UserRegisterResponseDto;
import com.monkmarket.identity_service.dto.response.UserLoginResponseDto;
import com.monkmarket.identity_service.service.IdentityService;
import com.monkmarket.response.ApiResponse;
import com.monkmarket.response.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class IdentityController {

    private final IdentityService identityService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserRegisterResponseDto> register(@Valid @RequestBody UserRegisterRequestDto request){
        return ApiResponseBuilder.created("User registered Succesfully", identityService.registerUser(request));
    }

    @PostMapping("/login")
    public ApiResponse<UserLoginResponseDto> loginUser(@Valid @RequestBody UserLoginRequestDto request, HttpServletRequest http){
        return ApiResponseBuilder.success("Login successfully", identityService.loginUser(request, clientInfo(http)));
    }

    @PostMapping("/refresh")
    public ApiResponse<UserLoginResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto request, HttpServletRequest http){
        return ApiResponseBuilder.success("Token refreshed", identityService.refresh(request.refreshToken(), clientInfo(http)));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody RefreshTokenRequestDto request) {
        identityService.logout(request.refreshToken());
        return ApiResponseBuilder.success("Logged out", null);
    }


    private ClientInfo clientInfo(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
        return new ClientInfo(ip, request.getHeader("User-Agent"));
    }
}
