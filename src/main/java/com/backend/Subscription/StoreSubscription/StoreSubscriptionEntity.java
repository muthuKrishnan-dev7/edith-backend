package com.backend.Subscription.StoreSubscription;

import com.backend.Store.Store.StoreEntity;
import com.backend.Subscription.SubscriptionPlans.SubscriptionPlanEntity;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "store_subscription")
public class StoreSubscriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_plan_id", nullable = false)
    private SubscriptionPlanEntity subscriptionPlan;

    @Column(nullable = false)
    private LocalDateTime startDate;
    @Column(nullable = false)
    private LocalDateTime endDate;

//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private SubscriptionStatus status; // ACTIVE, EXPIRED, CANCELLED

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
