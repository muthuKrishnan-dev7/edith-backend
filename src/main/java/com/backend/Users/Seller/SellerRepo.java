package com.backend.Users.Seller;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerRepo extends JpaRepository<SellerEntity, Long> {

    Optional<SellerEntity> findByEmail(String username);
    Optional<SellerEntity> findByPhone(String username);

    Boolean existsByEmail(String email);
    Boolean existsByPhone(String phone);

}
