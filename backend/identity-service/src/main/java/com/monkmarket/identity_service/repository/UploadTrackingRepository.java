package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.common.enums.State;
import com.monkmarket.identity_service.entity.helper.UploadTracking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UploadTrackingRepository extends JpaRepository<UploadTracking, UUID> {
    List<UploadTracking> findByStatusAndExpiresAtBefore(State status, Instant expiresAt);
    Optional<UploadTracking> findByTemporaryKeyAndOwnerId(String temporaryKey, UUID ownerId);
    long countByOwnerIdAndCreatedAtAfter(UUID ownerId, Instant since);
    long countByOwnerIdAndStatusAndExpiresAtAfter(UUID ownerId, State status, Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT u
    FROM UploadTracking u
    WHERE u.temporaryKey = :key
      AND u.ownerId = :owner
""")
    Optional<UploadTracking> findByTemporaryKeyAndOwnerIdForUpdate(
            @Param("key") String key,
            @Param("owner") UUID owner
    );
}
