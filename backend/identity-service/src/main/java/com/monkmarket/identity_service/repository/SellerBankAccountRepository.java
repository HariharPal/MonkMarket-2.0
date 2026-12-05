package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.entity.seller.SellerBankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SellerBankAccountRepository  extends JpaRepository<SellerBankAccount, UUID> {
    Optional<SellerBankAccount> findBySellerId(UUID accountId);

    boolean existsBySellerId(UUID sellerId);

}
