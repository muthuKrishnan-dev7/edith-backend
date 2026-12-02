package com.backend.Subscription.SubscriptionPayments;

import com.backend.Common.Enums.PaymentStatus;
import com.backend.Subscription.StoreSubscription.StoreSubscriptionEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@Table(name = "subscription_payments")
public class SubscriptionPaymentsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id")
    @Column(nullable = false)
    private StoreSubscriptionEntity subscription;

    @Column(nullable = false)
    private Long storeId;
    @Column(nullable = false)
    private Long planId;

    @Column(nullable = false, unique = true)
    private String razorpayOrderId;
    @Column(unique = true)
    private String razorpayPaymentId;
    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "payment_status")
    private PaymentStatus status = PaymentStatus.PENDING;

    private LocalDateTime paid_at;

}
