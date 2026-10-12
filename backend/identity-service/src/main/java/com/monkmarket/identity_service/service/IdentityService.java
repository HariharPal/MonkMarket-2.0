package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.internal.ClientInfo;
import com.monkmarket.identity_service.dto.request.UserRegisterRequestDto;
import com.monkmarket.identity_service.dto.request.UserLoginRequestDto;
import com.monkmarket.identity_service.dto.response.UserRegisterResponseDto;
import com.monkmarket.identity_service.dto.response.UserLoginResponseDto;
import org.springframework.stereotype.Service;

import java.util.UUID;

public interface IdentityService{
    UserRegisterResponseDto registerUser(UserRegisterRequestDto request);
    UserLoginResponseDto loginUser(UserLoginRequestDto request, ClientInfo client);
    UserLoginResponseDto refresh(String refreshToken, ClientInfo client);
    void logout(String refreshToken);

    void logoutAll(UUID userId);

}