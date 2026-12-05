package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.ListingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(
        name = "seller_listings",
        schema = "commerce",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_seller_listing_product", columnNames = {"seller_id", "product_id"}),
                @UniqueConstraint(name = "uk_seller_listing_id_seller", columnNames = {"listing_id", "seller_id"})
        },
        indexes = @Index(name = "idx_seller_listings_product_status", columnList = "product_id, listing_status")
)
@Getter
@Setter
@NoArgsConstructor
public class SellerListing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "listing_id", nullable = false, updatable = false)
    private UUID listingId;

    @Column(name = "seller_id", nullable = false, updatable = false)
    private UUID sellerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "supplemental_attributes", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> supplementalAttributes = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "listing_status", nullable = false, length = 30)
    private ListingStatus status = ListingStatus.DRAFT;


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
