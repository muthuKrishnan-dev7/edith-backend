package com.backend.Products.Catalog.Categories.SubCategory;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Exception.Custom.Product.SubCategoryNotFoundException;
import com.backend.Products.Catalog.Categories.Category.CategoryEntity;
import com.backend.Products.Catalog.Categories.Category.CategoryRepo;
import com.backend.Products.Catalog.Categories.SubCategory.DTOs.RequestSubCat;
import com.backend.Products.Catalog.Categories.SubCategory.DTOs.ResponseSubCat;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import com.backend.Core.TenantResolve.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubCategoryService {

    private final SubCategoryRepo repo;
    private final CategoryRepo categoryRepo;
    private final StoreAccessService storeAccessService;

    public SubCategoryService(SubCategoryRepo repo, CategoryRepo categoryRepo, StoreAccessService storeAccessService) {
        this.repo = repo;
        this.categoryRepo = categoryRepo;
        this.storeAccessService = storeAccessService;
    }


//  ============================== Add SubCategory Method - ✅ ==============================

    public ApiResponseMsg addSubCategory(RequestSubCat request){
        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);
        CategoryEntity category = categoryRepo.findById(request.categoryId())
                .orElseThrow(()->new RuntimeException("Category not found."));
        SubCategoryEntity subCategory = new SubCategoryEntity();
        subCategory.setStore(store);
        subCategory.setCategory(category);
        subCategory.setSubcategoryName(request.subcategoryName());
        repo.save(subCategory);
        return new ApiResponseMsg("Subcategory successfully added.");
    }

//  ============================== Delete SubCategory Method - ✅ ==============================

    public ApiResponseMsg deleteSubcategory(Long id) {
        SubCategoryEntity subCategory = repo.findById(id).orElseThrow(SubCategoryNotFoundException::new);
        subCategory.setActive(false);
        repo.save(subCategory);
        return new ApiResponseMsg("Subcategory successfully deleted.");
    }


}
