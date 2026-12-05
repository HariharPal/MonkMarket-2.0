package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.entity.seller.SellerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SellerProfileRepository extends JpaRepository<SellerProfile, UUID> {

    Page<SellerProfile> findAllBySellerStatus(SellerStatus status, Pageable pageable);

    List<SellerProfile> findAllBySellerStatusOrderByAppliedAtAsc(SellerStatus sellerStatus);

    Optional<SellerProfile> findBySellerId(UUID sellerId);

    Page<SellerProfile> findAllBy(Pageable pageable);


}