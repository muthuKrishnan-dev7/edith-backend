package com.backend.Products.Catalog.Categories.Category;

import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Exception.Custom.Store.StoreInactiveException;
import com.backend.Products.Catalog.Categories.Category.DTOs.RequestCategory;
import com.backend.Products.Catalog.Categories.Category.DTOs.ResponseCategory;
import com.backend.Products.Catalog.Categories.Category.DTOs.ResponseCategory2;
import com.backend.Products.Catalog.Categories.SubCategory.DTOs.ResponseSubCat;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryEntity;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryRepo;
import com.backend.Core.TenantResolve.TenantContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepo repo;
    private final SubCategoryRepo subCategoryRepo;
    private final StoreAccessService storeAccessService;

    public CategoryService(CategoryRepo repo, SubCategoryRepo subCategoryRepo, StoreAccessService storeAccessService) {
        this.repo = repo;
        this.subCategoryRepo = subCategoryRepo;
        this.storeAccessService = storeAccessService;
    }
//  ============================== Get Categories & Subcategories - ✅ ==============================
    public List<ResponseCategory> getCategories() {
        Long tenantId = TenantContext.getCurrentTenantId();
        if(!storeAccessService.isStoreActive(tenantId)){
            throw new StoreInactiveException();
        }

        List<CategoryEntity> categories = repo.findByActiveTrue();
        List<SubCategoryEntity> allSubs = subCategoryRepo.findByStore_IdAndActiveTrue(tenantId);
        Map<Long, List<SubCategoryEntity>> groupedByCategoryId = allSubs.stream()
                .collect(Collectors.groupingBy(sc->sc.getCategory().getId()));

        return categories.stream()
                .map(cat->new ResponseCategory(
                        cat.getId(),
                        cat.getCategoryName(),
                        groupedByCategoryId
                                .getOrDefault(cat.getId(), List.of())
                                .stream()
                                .map(sc -> new ResponseSubCat(sc.getId(), sc.getSubcategoryName()))
                                .toList()
                ))
                .toList();
    }

//  ============================== GetCategories Only - ✅ ==============================
    public List<ResponseCategory2> getCategories2() {
        Long tenantId = TenantContext.getCurrentTenantId();
        if(!storeAccessService.isStoreActive(tenantId)){
            throw new StoreInactiveException();
        }
        List<CategoryEntity> categoryEntityList = repo.findByActiveTrue();
        List<ResponseCategory2> response = new ArrayList<>();
        for(CategoryEntity ch : categoryEntityList){
            ResponseCategory2 dto = new ResponseCategory2(
                    ch.getId(),
                    ch.getCategoryName()
            );
            response.add(dto);
        }
        return response;
    }

//  ============================== Add Category - ✅ ==============================
    public ApiResponseMsg addCategory(RequestCategory request){
        CategoryEntity category = new CategoryEntity();
        category.setCategoryName(request.categoryName().trim().toUpperCase(Locale.ROOT));
        category.setActive(request.active());
        repo.save(category);
        return new ApiResponseMsg("Category added successfully");
    }

}
