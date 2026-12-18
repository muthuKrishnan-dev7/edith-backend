package com.backend.Products.Core.Product;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepo extends JpaRepository<ProductEntity, Long> {


    //    ==================== For Customers ====================

    @Query(value = """
        select p from ProductEntity p
        where p.store.id = :storeId
          and p.deletedAt is null
          and p.active = true
          and exists (select 1 from ProductVariantEntity v
                      where v.product = p
                        and v.active = true
                        and v.deletedAt is null)
        """,
            countQuery = """
        select count(p) from ProductEntity p
        where p.store.id = :storeId
          and p.deletedAt is null
          and p.active = true
          and exists (select 1 from ProductVariantEntity v
                      where v.product = p
                        and v.active = true
                        and v.deletedAt is null)
        """)
    Page<ProductEntity> fetchCustomerAllProducts(
            @Param("storeId") Long storeId,
            Pageable pageable);

    Optional<ProductEntity> findByIdAndStoreIdAndDeletedAtIsNullAndActiveIsTrue(Long productId, Long id);


    //    ==================== For Sellers ====================

    @Query(value = """
        select p from ProductEntity p
        join fetch p.category
        left join fetch p.subcategory
        join fetch p.attributeType
        join fetch p.gender
        left join fetch p.feature
        left join fetch p.material
        where p.store.id = :storeId
          and p.deletedAt is null
        """,
            countQuery = """
        select count(p) from ProductEntity p
        where p.store.id = :storeId
          and p.deletedAt is null
        """)
    Page<ProductEntity> fetchSellerAllProducts(
            @Param("storeId") Long storeId,
            Pageable pageable);


    Optional<ProductEntity> findByIdAndStore_Id(Long productId, Long storeId); // ===== Get Product by Id for Edit =====
    boolean existsByStoreIdAndSlug(Long storeId, String slug);  // ===== Check is the added product is already exist or not =====

    @Modifying
    @Query(value = "DELETE FROM product WHERE deleted_at <= :now", nativeQuery = true)
    int deleteExpired(@Param("now") LocalDateTime now);  // ====== For Delete Product ======

}