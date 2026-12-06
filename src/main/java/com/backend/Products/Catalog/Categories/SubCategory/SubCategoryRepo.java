package com.backend.Products.Catalog.Categories.SubCategory;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubCategoryRepo extends JpaRepository<SubCategoryEntity, Long> {

//    ============================= For UserPurpose ============================
      @Query("select s from SubCategoryEntity s join fetch s.category")
      List<SubCategoryEntity> findAllWithCategory();


//    ============================= For SellerPurpose ============================

    List<SubCategoryEntity> findByStore_IdAndActiveTrue(Long storeId);

}
