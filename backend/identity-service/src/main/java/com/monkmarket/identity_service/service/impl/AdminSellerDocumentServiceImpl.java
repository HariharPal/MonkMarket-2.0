package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.common.enums.SellerDocumentStatus;
import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.dto.request.SellerRejectionRequestDto;
import com.monkmarket.identity_service.dto.response.SellerDocumentResponseDto;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.mapper.SellerDocumentMapper;
import com.monkmarket.identity_service.repository.RoleRepository;
import com.monkmarket.identity_service.repository.SellerDocumentRepository;
import com.monkmarket.identity_service.repository.SellerProfileRepository;
import com.monkmarket.identity_service.service.AdminSellerDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSellerDocumentServiceImpl implements AdminSellerDocumentService {

    private final RoleRepository roleRepository;
    private final SellerDocumentRepository sellerDocumentRepository;
    private final SellerDocumentMapper sellerDocumentMapper;
    private final SellerProfileRepository sellerProfileRepository;

    @Transactional
    public SellerDocumentResponseDto verifyDocument(UUID documentId, UUID adminId)  {
        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")) {
            throw AppException.forbidden("Admin access required");
        }


        SellerDocument document = sellerDocumentRepository.findById(documentId).orElseThrow(()-> AppException.notFound("Document does not exist ", documentId));

        UUID sellerId = document.getSellerId();
        SellerProfile sellerInfo = sellerProfileRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Document does not exist ", sellerId));

        if(sellerInfo.getSellerStatus() != SellerStatus.UNDER_REVIEW) {
            throw AppException.conflict("Seller is checked yet");
        }

        if(document.getStatus() != SellerDocumentStatus.PENDING) {
            throw AppException.conflict("Document is verified or rejected already");
        }


        Instant now = Instant.now();
        document.setReviewedAt(now);
        document.setReviewedBy(adminId);
        document.setStatus(SellerDocumentStatus.VERIFIED);

        sellerDocumentRepository.save(document);


        return sellerDocumentMapper.toDto(document);
    }

    @Transactional
    public SellerDocumentResponseDto rejectDocument(UUID documentId, SellerRejectionRequestDto request, UUID adminId) {
        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
        if(isAdminRole == null || !isAdminRole.contains("ADMIN")) {
            throw AppException.forbidden("Admin access required");
        }

        SellerDocument document = sellerDocumentRepository.findById(documentId).orElseThrow(()->AppException.notFound("Document does not exist", documentId));

        UUID sellerId = document.getSellerId();

        SellerProfile sellerProfile = sellerProfileRepository.findBySellerId(sellerId).orElseThrow(()-> AppException.notFound("Seller does not exist", sellerId));

        if(sellerProfile.getSellerStatus() != SellerStatus.UNDER_REVIEW){
            throw AppException.conflict("Application must be under review before document verification");
        }

        if(document.getStatus() != SellerDocumentStatus.PENDING) {
            throw AppException.conflict("Document is verified or rejected already");
        }

        document.setStatus(SellerDocumentStatus.REJECTED);
        Instant now = Instant.now();
        document.setReviewedAt(now);
        document.setReviewedBy(adminId);
        document.setRejectionReason(request.reason().trim());

        sellerDocumentRepository.save(document);
        return sellerDocumentMapper.toDto(document);
    }

//    @Transactional
//    public SellerDocumentResponseDto reopenDocument(UUID documentId,  UUID adminId)  {
//        List<String> isAdminRole = roleRepository.findRoleNamesByUserId(adminId);
//        if(isAdminRole == null || !isAdminRole.contains("ADMIN")) {
//            throw AppException.forbidden("Admin access required");
//        }
//
//        SellerDocument document = sellerDocumentRepository.findById(documentId).orElseThrow(()-> AppException.notFound("Document does not exist", documentId));
//        if(document.getStatus() == SellerDocumentStatus.PENDING){
//            throw AppException.badRequest("Document are not yet explored");
//        }
//
//        Instant now = Instant.now();
//        document.setReviewedAt(now);
//        document.setReviewedBy(adminId);
//        document.setStatus(SellerDocumentStatus.PENDING);
//        document.setRejectionReason(null);
//
//        sellerDocumentRepository.save(document);
//        return sellerDocumentMapper.toDto(document);
//    }
}
