package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.MediaType;
import com.monkmarket.commerceservice.config.enums.UploadStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "product_media_uploads",
        schema = "commerce",
        uniqueConstraints = @UniqueConstraint(name = "uk_product_media_upload_temp_key", columnNames = "temporary_storage_key"),
        indexes = {
                @Index(name = "idx_product_media_upload_seller_status", columnList = "seller_id, upload_status"),
                @Index(name = "idx_product_media_upload_expiry", columnList = "expires_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ProductMediaUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "upload_id", nullable = false, updatable = false)
    private UUID uploadId;

    @Column(name = "seller_id", nullable = false, updatable = false)
    private UUID sellerId;

    @Column(name = "temporary_storage_key", nullable = false, length = 500)
    private String temporaryStorageKey;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "expected_size_bytes", nullable = false)
    private long expectedSizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, length = 20)
    private MediaType mediaType;

    @Enumerated(EnumType.STRING)
    @Column(name = "upload_status", nullable = false, length = 20)
    private UploadStatus status = UploadStatus.PENDING;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
