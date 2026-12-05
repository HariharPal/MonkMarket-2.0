package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.common.enums.Provider;
import com.monkmarket.identity_service.entity.auth.AuthIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuthIdentifierRepository extends JpaRepository<AuthIdentifier, UUID> {
    Optional<AuthIdentifier> findByUser_EmailIgnoreCaseAndProvider(String email, Provider provider);

}
