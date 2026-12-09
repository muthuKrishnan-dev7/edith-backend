package com.backend.Products.Core.Product.Service;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.Product.ProductNotFoundException;
import com.backend.Exception.Custom.Store.StoreInactiveException;
import com.backend.Products.Catalog.Categories.Category.CategoryEntity;
import com.backend.Products.Catalog.Categories.Category.CategoryRepo;
import com.backend.Products.Catalog.Categories.DTOs.GetCategory;
import com.backend.Products.Catalog.Categories.DTOs.GetSubCategory;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryEntity;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryRepo;
import com.backend.Products.Core.Product.DTOs.UserProductResponse.GetImage;
import com.backend.Products.Core.Product.DTOs.UserProductResponse.GetProduct;
import com.backend.Products.Core.Product.DTOs.UserProductResponse.GetVariant;
import com.backend.Products.Core.Product.ProductEntity;
import com.backend.Products.Core.Product.ProductRepo;
import com.backend.Products.Core.ProductImages.ProductImageEntity;
import com.backend.Products.Core.ProductImages.ProductImageRepo;
import com.backend.Products.Core.ProductVariant.ProductVariantEntity;
import com.backend.Products.Core.ProductVariant.ProductVariantRepo;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserProductService {

    private final ProductRepo productRepo;
    private final StoreRepo storeRepo;
    private final ProductVariantRepo variantRepo;
    private final ProductImageRepo imageRepo;
    private final CategoryRepo categoryRepo;
    private final SubCategoryRepo subCategoryRepo;

    public UserProductService(ProductRepo productRepo, StoreRepo storeRepo, ProductVariantRepo variantRepo, ProductImageRepo imageRepo, CategoryRepo categoryRepo, SubCategoryRepo subCategoryRepo) {
        this.productRepo = productRepo;
        this.storeRepo = storeRepo;
        this.variantRepo = variantRepo;
        this.imageRepo = imageRepo;
        this.categoryRepo = categoryRepo;
        this.subCategoryRepo = subCategoryRepo;
    }

    @Transactional(readOnly = true)
    public List<GetProduct> getAllProduct() {
        Long storeId = TenantContext.getCurrentTenantId();
        StoreEntity store = storeRepo.findByIdAndActiveTrue(storeId)
                .orElseThrow(StoreInactiveException::new);

        List<ProductEntity> products =
                productRepo.findByStoreIdAndDeletedAtIsNullAndActiveIsTrue(store.getId());
        if (products.isEmpty()) {
            throw new ProductNotFoundException();
        }

        // 1 query: all variants of these products
        List<Long> productIds = products.stream().map(ProductEntity::getId).toList();
        List<ProductVariantEntity> variants = variantRepo.findByProductIdIn(productIds);

        // 1 query: all images of these variants
        List<Long> variantIds = variants.stream().map(ProductVariantEntity::getId).toList();
        Map<Long, List<GetImage>> imagesByVariantId = variantIds.isEmpty()
                ? Map.of()
                : imageRepo.findByProductVariantIdIn(variantIds).stream()
                .map(this::toGetImage)
                .collect(Collectors.groupingBy(GetImage::productVariantId));

        Map<Long, List<GetVariant>> variantsByProductId = variants.stream()
                .map(v -> toGetVariant(v, imagesByVariantId.getOrDefault(v.getId(), List.of())))
                .collect(Collectors.groupingBy(GetVariant::productId));

        return products.stream()
                .map(p -> toGetProduct(p, variantsByProductId.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public GetProduct getProductById(Long productId) {
        Long storeId = TenantContext.getCurrentTenantId();
        StoreEntity store = storeRepo.findByIdAndActiveTrue(storeId)
                .orElseThrow(StoreInactiveException::new);

        ProductEntity product = productRepo
                .findByIdAndStoreIdAndDeletedAtIsNullAndActiveIsTrue(productId, store.getId())
                .orElseThrow(ProductNotFoundException::new);

        // variants
        List<ProductVariantEntity> variants =
                variantRepo.findByProductIdAndDeletedAtIsNull(product.getId());

        // images (1 query for all variants)
        List<Long> variantIds = variants.stream().map(ProductVariantEntity::getId).toList();
        Map<Long, List<GetImage>> imagesByVariantId = variantIds.isEmpty()
                ? Map.of()
                : imageRepo.findByProductVariantIdIn(variantIds).stream()
                .map(this::toGetImage)
                .collect(Collectors.groupingBy(GetImage::productVariantId));

        // variants -> DTO (images attach)
        List<GetVariant> variantResult = variants.stream()
                .map(v -> toGetVariant(v, imagesByVariantId.getOrDefault(v.getId(), List.of())))
                .toList();

        return toGetProduct(product, variantResult);
    }

    @Transactional(readOnly = true)
    public List<GetCategory> getCategoryLists() {
        Long storeId = TenantContext.getCurrentTenantId();
        storeRepo.findByIdAndActiveTrue(storeId)
                .orElseThrow(StoreInactiveException::new);

        // 1 query: all subcategories (category-yoda fetch panrom)
        List<SubCategoryEntity> subCategories = subCategoryRepo.findAllWithCategory();
        if (subCategories.isEmpty()) {
            return List.of();
        }

        // Category-wise group panrom
        Map<CategoryEntity, List<GetSubCategory>> grouped = subCategories.stream()
                .collect(Collectors.groupingBy(
                        SubCategoryEntity::getCategory,
                        LinkedHashMap::new,
                        Collectors.mapping(
                                sub -> new GetSubCategory(sub.getId(), sub.getSubcategoryName()),
                                Collectors.toList()
                        )
                ));

        return grouped.entrySet().stream()
                .map(e -> new GetCategory(
                        e.getKey().getId(),
                        e.getKey().getCategoryName(),
                        e.getValue()
                ))
                .toList();
    }



//    ============================ Common Methods for GetProducts ============================

    private GetProduct toGetProduct(ProductEntity p, List<GetVariant> variants) {
        return new GetProduct(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getSlug(),
                p.getCategory().getCategoryName(),
                p.getSubcategory().getSubcategoryName(),
                p.getAttributeType().getAttributeName(),
                p.getGender().getGender(),
                p.getFeature().getIcon(),
                p.getFeature().getLabel(),
                p.getMaterial().getMaterialName(),
                p.getActive(),
                variants
        );
    }

    private GetVariant toGetVariant(ProductVariantEntity v, List<GetImage> images) {
        return new GetVariant(
                v.getId(),
                v.getProduct().getId(),
                v.getAttributeValue().getLabel(),
                v.getColor().getName(),
                v.getColor().getHexCode(),
                v.getSku(),
                v.getStockQuantity(),
                v.getPrice(),
                v.getDiscount_price(),
                v.getActive(),
                images
        );
    }

    private GetImage toGetImage(ProductImageEntity i) {
        return new GetImage(
                i.getId(),
                i.getProductVariant().getId(),
                i.getImageUrl(),
                i.getPublicId(),
                i.getIsPrimary()
        );
    }

}
