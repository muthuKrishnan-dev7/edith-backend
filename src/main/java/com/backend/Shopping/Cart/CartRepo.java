package com.backend.Shopping.Cart;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepo extends JpaRepository<CartEntity, Long> {

    Optional<CartEntity> findByUserIdAndStoreIdAndVariantId(Long userId, Long storeId, Long variantId);
    Optional<CartEntity> findByIdAndUserIdAndStoreId(Long id, Long userId, Long storeId);

    @EntityGraph(attributePaths = {"variant", "variant.product"})
    List<CartEntity> findByUserIdAndStoreIdOrderByIdDesc(Long userId, Long storeId);

}
