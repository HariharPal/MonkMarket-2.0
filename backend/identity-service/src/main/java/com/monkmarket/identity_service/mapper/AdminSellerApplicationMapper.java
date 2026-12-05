package com.monkmarket.identity_service.mapper;

import com.monkmarket.identity_service.dto.response.AdminSellerApplicationResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerProfile;

public interface AdminSellerApplicationMapper {
    public AdminSellerApplicationResponseDto toDto(SellerProfile profile);
}
