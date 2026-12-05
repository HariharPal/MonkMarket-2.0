package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.entity.seller.SellerPickupAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SellerPickupAddressRepository extends JpaRepository<SellerPickupAddress, UUID> {
    List<SellerPickupAddress> findAllBySellerId(UUID sellerId);
    List<SellerPickupAddress> findAllBySellerIdOrderByCreatedAtAsc(UUID sellerId);
    Optional<SellerPickupAddress> findByAddressIdAndSellerId(UUID addressId, UUID sellerId);
    Optional<SellerPickupAddress> findFirstBySellerIdAndIsDefaultTrue(UUID sellerId);
    boolean existsBySellerIdAndIsDefaultTrue(UUID sellerId);
}
