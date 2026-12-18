package com.backend.Store.StoreCommerce;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreCommerceRepo extends JpaRepository<StoreCommerceEntity, Long> {

    Optional<StoreCommerceEntity> findByStoreId(Long storeId);
}
