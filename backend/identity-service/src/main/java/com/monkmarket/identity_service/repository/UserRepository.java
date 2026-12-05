package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
}
