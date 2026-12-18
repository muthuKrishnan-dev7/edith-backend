package com.backend.Store.StoreBranding;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreBrandingRepo extends JpaRepository<StoreBrandingEntity, Long> {

    Optional<StoreBrandingEntity> findByStoreId(Long storeId);

}
