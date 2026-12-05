package com.monkmarket.identity_service.entity.helper;

import com.monkmarket.identity_service.common.enums.Purpose;
import com.monkmarket.identity_service.common.enums.State;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "upload_tracking", indexes = @Index(name = "idx_upload_tracking_owner_status", columnList = "owner_id,status"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "upload_id",  nullable = false, updatable = false)
    private UUID uploadId;

    @Column(name = "owner_id", nullable = false, updatable = false)
    private UUID ownerId;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private Purpose purpose;

    @Column(name = "temporary_key", nullable = false, unique = true, length = 700)
    private String temporaryKey;

    @Column(name = "declared_content_type", nullable = false, length = 150)
    private String declaredContentType;

    @Column(name = "declared_size_bytes", nullable = false)
    private long declaredSizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default private
    State status = State.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "confirmed_at") private Instant confirmedAt;
    @Column(name = "final_key", length = 700) private String finalKey;

    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); if (status == null) status = State.PENDING; }
}
