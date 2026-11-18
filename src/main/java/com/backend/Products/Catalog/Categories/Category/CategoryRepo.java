package com.backend.Products.Catalog.Categories.Category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepo extends JpaRepository<CategoryEntity, Long> {

    @Query("select c from CategoryEntity c where exists (select 1 from SubCategoryEntity s where s.category = c)")
    List<CategoryEntity> findAllWithSubCategories();


    List<CategoryEntity> findByActiveTrue();

}
