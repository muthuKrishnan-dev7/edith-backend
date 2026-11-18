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
    @MapsId
    @JoinColumn(name = "store_id")
    private StoreEntity store;

    @Column(name = "currency_code", columnDefinition = "CHAR(3)", nullable = false)
    private String currencyCode; // INR / DOLLAR
    @Column(name = "currency_symbol", length = 5, nullable = false)
    private String currencySymbol;  // ₹

    private Boolean taxEnabled;  // For know is tax enabled or not
    private String taxName;  // store tax name GST / VAT
    private BigDecimal taxRate;  // store the Tax rate in % 18/22/5
    private Boolean shippingEnabled; // For Know is shipping charge enabled or not
    private BigDecimal shippingCharge;  // store the default shipping charge
    private BigDecimal freeShippingAbove;  // store the min amount of start free shipping

    @Column(name = "delivery_min_days", nullable = false)
    private Short deliveryMinDays;
    @Column(name = "delivery_max_days", nullable = false)
    private Short deliveryMaxDays;

    @Column(name = "return_window_days", nullable = false)
    private Short returnWindowDays;
    @Column(name = "refund_processing_days", nullable = false)
    private Short refundProcessingDays;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = OffsetDateTime.now();
    }
}