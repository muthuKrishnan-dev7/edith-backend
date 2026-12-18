package com.backend.Products.Core.ProductVariant;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository
public interface ProductVariantRepo extends JpaRepository<ProductVariantEntity, Long> {

//    ==================== For UserPurpose methods ====================

    @EntityGraph(attributePaths = {"product", "attributeValue", "color"})
    List<ProductVariantEntity> findByProductIdIn(List<Long> productIds);

    @Query("""
        select v from ProductVariantEntity v
        join fetch v.product p
        join fetch v.attributeValue
        left join fetch v.color
        where v.id in :ids
          and p.store.id = :storeId
        """)
    List<ProductVariantEntity> findForCheckout(@Param("ids") List<Long> ids,
                                               @Param("storeId") Long storeId);



//    ==================== For SellerPurpose methods ====================

    @Query("""
        select v from ProductVariantEntity v
        join fetch v.attributeValue
        join fetch v.color
        where v.product.id in :productIds
          and v.deletedAt is null
        order by v.id asc
        """)
    List<ProductVariantEntity> fetchVariantsByProductIds(
            @Param("productIds") List<Long> productIds);





    List<ProductVariantEntity> findByProduct_Id(Long productId);
    List<ProductVariantEntity> findByProductIdAndDeletedAtIsNull(Long productId);
    Optional<ProductVariantEntity> findByIdAndProduct_Id(Long variantId, Long productId);
    Integer countByProduct_Id(Long productId);

    // ProductVariantRepo
    @Modifying
    @Query(value = "DELETE FROM product_variant WHERE deleted_at <= :now", nativeQuery = true)
    int deleteExpired(@Param("now") LocalDateTime now);


}
