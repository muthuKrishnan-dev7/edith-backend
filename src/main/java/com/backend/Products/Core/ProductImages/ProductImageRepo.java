package com.backend.Products.Core.ProductImages;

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
public interface ProductImageRepo extends JpaRepository<ProductImageEntity, Long> {

//    ==================== For UserPurpose methods ====================

    @EntityGraph(attributePaths = "productVariant")
    List<ProductImageEntity> findByProductVariantIdIn(List<Long> variantIds);

    @Query("""
        select i from ProductImageEntity i
        where i.productVariant.id in :variantIds
          and i.sortOrder = 1
          and i.deletedAt is null
        """)
    List<ProductImageEntity> findFirstImages(@Param("variantIds") List<Long> variantIds);



//    ==================== For SellerPurpose methods ====================


    @Query("""
        select i from ProductImageEntity i
        join fetch i.productVariant v
        where i.product.id in :productIds
          and i.deletedAt is null
          and v.deletedAt is null
        order by i.sortOrder asc, i.id asc
        """)
    List<ProductImageEntity> fetchImagesByProductIds(
            @Param("productIds") List<Long> productIds);


    Optional<ProductImageEntity> findByIdAndProductVariant_Id(Long Id, Long productVariantId);
    List<ProductImageEntity> findByProductVariant_Id(Long variantId);

    List<ProductImageEntity> findByProduct_Id(Long productId);

    // ProductImageRepo
    @Modifying
    @Query(value = """
    DELETE FROM product_image
    WHERE deleted_at <= :now
       OR product_variant_id IN (SELECT id FROM product_variant WHERE deleted_at <= :now)
    """, nativeQuery = true)
    int deleteExpired(@Param("now") LocalDateTime now);

//    ==================  method for save image url on order items ================
    Optional<ProductImageEntity> findFirstByProductVariant_IdAndDeletedAtIsNullOrderBySortOrderAsc(Long variantId);


}