package com.monkmarket.identity_service.entity.seller;

import com.monkmarket.identity_service.common.enums.BusinessType;
import com.monkmarket.identity_service.common.enums.SellerStatus;
import com.monkmarket.identity_service.dto.response.AdminSellerApplicationResponseDto;
import com.monkmarket.identity_service.entity.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="seller_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellerProfile {
    @Id
    @Column( name = "seller_id")
    private UUID sellerId;

    @OneToOne
    @MapsId
    @JoinColumn(name="seller_id")
    private User user;

    @Column(name="shop_name", nullable = false, length = 150)
    private String shopName;

    @Enumerated(EnumType.STRING)
    @Column(name="business_type", length = 40)
    private BusinessType businessType;

    @Column(name="shop_logo_storage_key", length = 500)
    private String shopLogoStorageKey;

    @Column(name="shop_description", length = 700)
    private String shopDescription;

    @Column(name="gst_number", length = 15)
    private String gstNumber;

    @Column(name="pan_number", length = 10)
    private String panNumber;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name="seller_status", length = 30, nullable = false)
    private SellerStatus sellerStatus = SellerStatus.PENDING;

    @Column(name="rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name="reviewed_by")
    private UUID reviewedBy;

    @Column(name="applied_at")
    private LocalDateTime appliedAt;

    @Column(name="reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name="approved_at")
    private LocalDateTime approvedAt;

    @Column(name="created_at")
    private LocalDateTime createdAt;

    @Column(name="updated_at")
    private LocalDateTime updatedAt;


    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.appliedAt = now;
    }

}
