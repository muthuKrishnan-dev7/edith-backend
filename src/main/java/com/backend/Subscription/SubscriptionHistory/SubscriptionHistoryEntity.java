package com.backend.Subscription.SubscriptionHistory;

import com.backend.Store.Store.StoreEntity;
import com.backend.Subscription.SubscriptionPlans.SubscriptionPlanEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@Table(name = "subscription_history")
public class SubscriptionHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_plan_id", nullable = false)
    private SubscriptionPlanEntity subscriptionPlan;

    @Column(nullable = false)
    private BigDecimal price;

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

}
