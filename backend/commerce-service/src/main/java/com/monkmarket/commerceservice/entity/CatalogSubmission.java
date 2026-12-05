package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.CatalogSubmissionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "catalog_submissions",
        schema = "commerce",
        indexes = {
                @Index(name = "idx_catalog_submissions_seller_status", columnList = "seller_id, submission_status, created_at"),
                @Index(name = "idx_catalog_submissions_status_created", columnList = "submission_status, created_at"),
                @Index(name = "idx_catalog_submissions_target_product", columnList = "target_product_id")
        }
)
public class CatalogSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "submission_id", nullable = false, updatable = false)
    private UUID submissionId;

    @Column(name = "seller_id", nullable = false, updatable = false)
    private UUID sellerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_product_id")
    private Product targetProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "submission_payload", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> submissionPayload = new LinkedHashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "proposed_additional_attributes", columnDefinition = "jsonb", nullable = false)
    private List<Map<String, Object>> proposedAdditionalAttributes = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "proposed_variant_offers", columnDefinition = "jsonb", nullable = false)
    private List<Map<String, Object>> proposedVariantOffers = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "media_upload_ids", columnDefinition = "jsonb", nullable = false)
    private List<UUID> mediaUploadIds = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attribute_decisions", columnDefinition = "jsonb", nullable = false)
    private List<Map<String, Object>> attributeDecisions = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "submission_status", nullable = false, length = 30)
    private CatalogSubmissionStatus status = CatalogSubmissionStatus.PENDING_REVIEW;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_product_id")
    private Product resultProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_listing_id")
    private SellerListing resultListing;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
