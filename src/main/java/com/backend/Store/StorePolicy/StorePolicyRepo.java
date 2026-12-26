package com.backend.Store.StorePolicy;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StorePolicyRepo extends JpaRepository<StorePolicyEntity, Long> {

    Optional<StorePolicyEntity> findByStoreId(Long storeId);

}
