package com.monkmarket.identity_service.service;


import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.dto.response.AdminSellerApplicationResponseDto;
import com.monkmarket.identity_service.dto.response.AdminSellerProfileResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.UUID;

public interface AdminSellerApplicationService {

    Page<AdminSellerApplicationResponseDto> getApplications(
            SellerStatus status, Pageable pageable
    );

    AdminSellerProfileResponseDto getApplication(UUID sellerId);

    AdminSellerProfileResponseDto reviewApplication(UUID sellerId, UUID adminId);

    AdminSellerApplicationResponseDto approveApplication(UUID sellerId, UUID adminId) ;

    AdminSellerApplicationResponseDto rejectApplication(UUID sellerId, UUID adminId, String reason) ;
}
