package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.ListingStatus;
import com.monkmarket.commerceservice.config.enums.ModerationAction;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "listing_moderation_history",
        schema = "commerce",
        indexes = @Index(name = "idx_listing_moderation_listing_created", columnList = "listing_id, created_at")
)
public class ListingModerationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "moderation_id", nullable = false, updatable = false)
    private UUID moderationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private SellerListing listing;

    @Column(name = "actor_id", nullable = false)
    private UUID actorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 30)
    private ModerationAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private ListingStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private ListingStatus toStatus;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
