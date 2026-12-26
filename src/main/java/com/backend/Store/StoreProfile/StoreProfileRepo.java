package com.backend.Store.StoreProfile;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreProfileRepo extends JpaRepository<StoreProfileEntity, Long> {

    Optional<StoreProfileEntity> findByStoreId(Long storeId);

}

