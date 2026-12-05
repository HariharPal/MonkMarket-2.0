package com.monkmarket.identity_service.service;


import com.monkmarket.identity_service.common.enums.SellerDocumentType;
import com.monkmarket.identity_service.dto.request.CreateUploadRequestDto;
import com.monkmarket.identity_service.dto.response.UploadCommitResponseDto;
import com.monkmarket.identity_service.dto.response.UploadLinkResponseDto;

import java.util.UUID;

public interface UploadService {
    public UploadLinkResponseDto create(UUID owner, CreateUploadRequestDto request);
    public UploadCommitResponseDto confirm(UUID owner, String key, SellerDocumentType documentType);
    public void expirePendingUploads();
    public String downloadLink(UUID owner, String key);
}
