package com.backend.Store.StorePolicy;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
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
    @JoinColumn(name = "store_id")
    private StoreEntity store;

    @Size(max = 10000)
    @Column(name = "privacy_policy", columnDefinition = "TEXT")
    private String privacyPolicy;

    @Size(max = 10000)
    @Column(name = "return_and_refund", columnDefinition = "TEXT")
    private String returnAndRefund;

    @Size(max = 10000)
    @Column(name = "shipping_policy", columnDefinition = "TEXT")
    private String shippingPolicy;

    @Size(max = 10000)
    @Column(name = "terms_and_conditions", columnDefinition = "TEXT")
    private String termsAndConditions;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = OffsetDateTime.now();
    }
}
