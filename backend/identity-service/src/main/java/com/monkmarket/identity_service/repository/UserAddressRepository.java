package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.entity.user.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserAddressRepository extends JpaRepository<UserAddress, UUID> {

    List<UserAddress> findByUser_UserId(UUID userId);

    Optional<UserAddress> findByAddressIdAndUser_UserId(UUID addressId, UUID userId);

    @Modifying
    @Query("update UserAddress a set a.defaultAddress = false where a.user.userId = :userId")
    void clearDefaultForUser(@Param("userId") UUID userId);

    @Modifying
    @Query("update UserAddress a set a.defaultAddress = true where a.addressId = :addressId")
    void setDefault(@Param("addressId") UUID addressId);
}