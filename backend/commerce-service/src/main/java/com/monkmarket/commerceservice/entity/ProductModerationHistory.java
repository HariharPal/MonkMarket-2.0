package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.ModerationAction;
import com.monkmarket.commerceservice.config.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "product_moderation_history",
        schema = "commerce",
        indexes = @Index(name = "idx_product_moderation_product_created", columnList = "product_id, created_at")
)
@Getter
@Setter
@NoArgsConstructor
public class ProductModerationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "moderation_id", nullable = false, updatable = false)
    private UUID moderationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "actor_id", nullable = false)
    private UUID actorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 30)
    private ModerationAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private ProductStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private ProductStatus toStatus;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
