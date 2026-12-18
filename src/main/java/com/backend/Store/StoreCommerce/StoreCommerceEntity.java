package com.backend.Store.StoreCommerce;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "store_commerce_settings")
@Getter @Setter
public class StoreCommerceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private StoreEntity store;

    private Boolean whatsappEnabled;

    @Column(name = "currency_code")
    private String currencyCode; // INR / DOLLAR
    @Column(name = "currency_symbol")
    private String currencySymbol;  // ₹

    private Boolean codEnabled;
    private Boolean onlinePaymentEnabled;

    private Boolean shippingChargeEnabled;
    private BigDecimal shippingCharge;
    private Boolean freeShippingEnabled;
    private BigDecimal freeShippingAbove;

    private Boolean taxEnabled;
    private String taxName;
    private BigDecimal taxPercentage;

    @Column(name = "delivery_min_days")
    private Integer deliveryMinDays;
    @Column(name = "delivery_max_days")
    private Integer deliveryMaxDays;

    private Boolean returnEnabled;
    @Column(name = "return_window_days")
    private Integer returnWindowDays;

    private Boolean refundEnabled;
    @Column(name = "refund_processing_days")
    private Integer refundProcessingDays;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = OffsetDateTime.now();
    }

}