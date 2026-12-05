package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.OfferStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(
        name = "seller_offers",
        schema = "commerce",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_seller_offer_listing_variant",
                columnNames = {"listing_id", "variant_id"}
        ),
        indexes = {
                @Index(name = "idx_seller_offers_seller_status", columnList = "seller_id, offer_status"),
                @Index(name = "idx_seller_offers_variant_status", columnList = "variant_id, offer_status")
        }
)
public class SellerOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="offer_id", nullable = false, updatable = false)
    private UUID offerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(name="listing_id", referencedColumnName = "listing_id", nullable = false),
            @JoinColumn(name="seller_id", referencedColumnName = "seller_id", nullable = false, insertable = false, updatable = false)
    })
    private SellerListing sellerListing;

    @Column(name="seller_id", nullable = false, updatable = false)
    private UUID sellerId;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="variant_id", nullable = false)
    private ProductVariant variant;


    @Column(name="seller_sku", nullable = false, length = 100)
    private String sellerSku;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name="compare_at_price",  precision = 12, scale = 2)
    private BigDecimal compareAtPrice;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(name = "offer_status", nullable = false, length = 30)
    private OfferStatus status = OfferStatus.DRAFT;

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
