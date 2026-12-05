package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "products",
        schema = "commerce",
        uniqueConstraints = @UniqueConstraint(name = "uk_products_slug", columnNames = "slug"),
        indexes = {
                @Index(name = "idx_products_category_status", columnList = "category_id, product_status"),
                @Index(name = "idx_products_brand_id", columnList = "brand_id"),
                @Index(name = "idx_products_status_created", columnList = "product_status, created_at")
        }
)
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="brand_id")
    private Brand brand;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(name = "short_description", length = 500)
    private String shortDescription;


    @Column(columnDefinition = "TEXT")
    private String description;


    @Column(nullable = false, length = 220)
    private String slug;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false, name="attributes")
    private Map<String, Object> attributes = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "product_status", nullable = false, length = 30)
    private ProductStatus status = ProductStatus.DRAFT;


    @Column(name = "created_by_actor_id")
    private UUID createdByActorId;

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
