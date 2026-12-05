package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;

import java.util.UUID;

public interface AdminSellerDocumentService {

    public SellerDocumentResponseDto verifyDocument(UUID documentId, UUID adminId);

    public SellerDocumentResponseDto rejectDocument(UUID documentId, SellerRejectionRequestDto request, UUID adminId);

}
