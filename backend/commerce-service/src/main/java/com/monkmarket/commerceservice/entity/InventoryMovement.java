package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.InventoryMovementType;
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
        name = "inventory_movements",
        schema = "commerce",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inventory_movement_offer_idempotency",
                columnNames = {"offer_id", "idempotency_key"}
        ),
        indexes = {
                @Index(name = "idx_inventory_movements_offer_created", columnList = "offer_id, created_at"),
                @Index(name = "idx_inventory_movements_reference", columnList = "reference_type, reference_id")
        }
)
public class InventoryMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "movement_id", nullable = false, updatable = false)
    private UUID movementId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offer_id", nullable = false)
    private SellerOffer offer;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, length = 30)
    private InventoryMovementType movementType;


    @Column(name = "on_hand_delta", nullable = false)
    private int onHandDelta;


    @Column(name = "reserved_delta", nullable = false)
    private int reservedDelta;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;


    @Column(name = "reference_type", length = 40)
    private String referenceType;

    @Column(name = "reference_id")
    private UUID referenceId;

    @Column(name = "actor_id")
    private UUID actorId;


    @Column(length = 500)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
