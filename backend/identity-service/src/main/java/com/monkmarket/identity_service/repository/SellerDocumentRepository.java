package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.common.enums.SellerDocumentStatus;
import com.monkmarket.identity_service.common.enums.SellerDocumentType;
import com.monkmarket.identity_service.entity.seller.SellerDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SellerDocumentRepository extends JpaRepository<SellerDocument, UUID> {

    List<SellerDocument> findAllBySellerIdOrderByUploadedAtDesc(UUID sellerId);

    List<SellerDocument> findAllByStatusOrderByUploadedAtAsc(SellerDocumentStatus status);

    Optional<SellerDocument> findBySellerIdAndDocumentType(UUID sellerId, SellerDocumentType documentType);

    boolean existsBySellerIdAndStorageKey(UUID sellerId, String storageKey);

}