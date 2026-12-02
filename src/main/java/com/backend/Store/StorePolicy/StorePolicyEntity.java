package com.backend.Store.StorePolicy;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "store_policies")
@Getter @Setter
public class StorePolicyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "store_id")
    private StoreEntity store;

    @Column(name = "return_policy", columnDefinition = "TEXT")
    private String returnPolicy;
    @Column(name = "refund_policy", columnDefinition = "TEXT")
    private String refundPolicy;
    @Column(name = "shipping_policy", columnDefinition = "TEXT")
    private String shippingPolicy;
    @Column(name = "privacy_policy", columnDefinition = "TEXT")
    private String privacyPolicy;
    @Column(name = "terms_policy", columnDefinition = "TEXT")
    private String termsPolicy;

    @Column(name = "help_text", columnDefinition = "TEXT")
    private String helpText;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = OffsetDateTime.now();
    }
}

// REFUND, SHIPPING, TERMS, PRIVACY  keep one row