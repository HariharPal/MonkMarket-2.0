package com.monkmarket.identity_service.mapper.impl;

import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import com.monkmarket.identity_service.mapper.SellerDocumentMapper;
import com.monkmarket.identity_service.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SellerDocumentMapperImpl implements SellerDocumentMapper {

    private final UploadService uploadService;

    public SellerDocumentResponseDto toDto(SellerDocument sellerDocument){
        return new SellerDocumentResponseDto(
                sellerDocument.getDocumentId(),
                sellerDocument.getDocumentType(),
                sellerDocument.getStatus(),
                sellerDocument.getRejectionReason(),
                uploadService.downloadLink(
                sellerDocument.getSellerId(),
                sellerDocument.getStorageKey()
        ), sellerDocument.getReviewedBy(), sellerDocument.getReviewedAt(), sellerDocument.getUploadedAt());
    }
}
