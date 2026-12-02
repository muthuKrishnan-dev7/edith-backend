package com.backend.Store.StorePaymentSetting;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "store_payment_settings")
@Getter @Setter
public class StorePaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    private String paymentProvider;

    private String paymentApi;
    private String paymentSecret;
    private String paymentWebhook;

    private Boolean active;

}
