package com.backend.Store.StorePaymentSetting;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "store_payment_credentials",
        uniqueConstraints = @UniqueConstraint(name = "uk_spc_store", columnNames = "store_id"))
@Getter @Setter @NoArgsConstructor
public class StorePaymentCredentialsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    private String paymentProvider;

    @Column(name = "key_id", nullable = false)
    private String keyId;
    @Column(name = "key_secret_enc", nullable = false, length = 512)
    private String keySecretEnc;
    @Column(name = "webhook_secret_enc", length = 512)
    private String webhookSecretEnc;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
