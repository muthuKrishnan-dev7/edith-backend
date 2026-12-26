package com.backend.Store.StorePaymentSetting;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StorePaymentCredentialsRepo extends JpaRepository<StorePaymentCredentialsEntity, Long> {
    Optional<StorePaymentCredentialsEntity> findByStoreId(Long storeId);
}
