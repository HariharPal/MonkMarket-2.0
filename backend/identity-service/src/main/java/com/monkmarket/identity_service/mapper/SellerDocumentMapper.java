package com.monkmarket.identity_service.mapper;

import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerDocument;

public interface SellerDocumentMapper {
    public SellerDocumentResponseDto toDto(SellerDocument sellerDocument);
}
