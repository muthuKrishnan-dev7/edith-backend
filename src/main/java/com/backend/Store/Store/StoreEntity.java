package com.backend.Store.Store;

import com.backend.StoreCreation.StoreType.StoreTypeEntity;
import com.backend.StoreCreation.Themes.ThemeEntity;
import com.backend.Subscription.SubscriptionPlans.SubscriptionPlanEntity;
import com.backend.Users.User.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "stores")
public class StoreEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(unique = true)
    private String storeCode;  // Auto-generated
    @Column(unique = true)
    private String storeDomain;
    private String storeName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_type", nullable = true)
    private StoreTypeEntity storeType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theme_key", nullable = false)
    private ThemeEntity theme;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "subscription", nullable = false)
//    private SubscriptionPlanEntity subscription;

    @Column(nullable = false)
    private LocalDate validFrom;
    @Column(nullable = false)
    private LocalDate validUntil;

    private Boolean active;

    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

}



