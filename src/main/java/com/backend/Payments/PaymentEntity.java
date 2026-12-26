package com.backend.Payments;

import com.backend.Orders.Enums.PaymentMethod;
import com.backend.Orders.Enums.PaymentStatus;
import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_payments_store_rzp_order", columnNames = {"store_id", "razorpay_order_id"}),
                @UniqueConstraint(name = "uk_payments_store_rzp_payment", columnNames = {"store_id", "razorpay_payment_id"})
        },
        indexes = @Index(name = "idx_payments_order", columnList = "order_id"))
@Getter @Setter
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrdersEntity order;

    @Column(nullable = false)
    private String razorpayOrderId;
    @Column(unique = true)
    private String razorpayPaymentId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency = "INR";
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;
    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    private String failureReason;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}