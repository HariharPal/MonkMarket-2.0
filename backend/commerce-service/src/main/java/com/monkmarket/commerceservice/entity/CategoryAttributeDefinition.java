package com.monkmarket.commerceservice.entity;

import com.monkmarket.commerceservice.config.enums.AttributeDataType;
import com.monkmarket.commerceservice.config.enums.AttributeScope;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "category_attribute_definitions",
        schema = "commerce",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_category_attribute_code",
                columnNames = {"category_id", "attribute_code"}
        ),
        indexes = @Index(name = "idx_category_attribute_category", columnList = "category_id")
)
public class CategoryAttributeDefinition {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "attribute_id", nullable = false, updatable = false)
    private UUID attributeId;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "attribute_code", nullable = false, length = 80)
    private String attributeCode;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false, length = 30)
    private AttributeDataType dataType;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope", nullable = false, length = 20)
    private AttributeScope scope;

    @Column(name = "is_required", nullable = false)
    private boolean required;

    @Column(name = "is_filterable", nullable = false)
    private boolean filterable;

    @Column(name = "is_searchable", nullable = false)
    private boolean searchable;


    @Column(length = 30)
    private String unit;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "allowed_values", columnDefinition = "jsonb", nullable = false)
    private List<String> allowedValues = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private List<String> aliases = new ArrayList<>();


    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_rules", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> validationRules = new HashMap<>();

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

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
