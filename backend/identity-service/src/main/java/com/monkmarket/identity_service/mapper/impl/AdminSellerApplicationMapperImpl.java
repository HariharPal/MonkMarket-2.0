package com.monkmarket.identity_service.mapper.impl;

import com.monkmarket.identity_service.dto.response.AdminSellerApplicationResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.mapper.AdminSellerApplicationMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AdminSellerApplicationMapperImpl implements AdminSellerApplicationMapper {
    public  AdminSellerApplicationResponseDto toDto(SellerProfile profile){
        String maskedGstNumber = "null";
        if(profile.getGstNumber() != null && profile.getGstNumber().length() == 15){
            maskedGstNumber = "***********" + profile.getGstNumber().substring(11);
        }
        String maskedPanNumber = "null";
        if(profile.getPanNumber() != null && profile.getPanNumber().length() == 10){
            maskedPanNumber = "******" + profile.getPanNumber().substring(6);
        }

        return new AdminSellerApplicationResponseDto(
                profile.getSellerId(),
                profile.getShopName(),
                profile.getBusinessType(),
                profile.getShopDescription(),
                maskedGstNumber,
                maskedPanNumber,
                profile.getSellerStatus(),
                profile.getRejectionReason(),
                profile.getReviewedBy(),
                profile.getAppliedAt(),
                profile.getReviewedAt(),
                profile.getApprovedAt()
        );
    }
}
