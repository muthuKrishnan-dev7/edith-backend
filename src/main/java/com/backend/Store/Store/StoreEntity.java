package com.backend.Store.Store;

import com.backend.StoreCreation.StoreType.StoreTypeEntity;
import com.backend.StoreCreation.Themes.ThemeEntity;
import com.backend.Subscription.SubscriptionPlans.SubscriptionPlanEntity;
import com.backend.Users.Seller.SellerEntity;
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
    @JoinColumn(name = "seller_id", nullable = false)
    private SellerEntity seller;

    @Column(unique = true, nullable = false)
    private String storeCode;  // Auto-generated
    @Column(unique = true)
    private String storeDomain=null;
    private String storeName=null;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_type")
    private StoreTypeEntity storeType=null;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theme_key")
    private ThemeEntity theme=null;

    private LocalDate validFrom=null;
    private LocalDate validUntil=null;

    private Boolean active=false;

    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

}



