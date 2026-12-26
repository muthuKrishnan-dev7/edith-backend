package com.backend.Products.Core.Product.Service;

import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.Product.ProductNotFoundException;
import com.backend.Exception.Custom.Store.StoreInactiveException;
import com.backend.Products.Catalog.Categories.Category.CategoryEntity;
import com.backend.Products.Catalog.Categories.Category.CategoryRepo;
import com.backend.Products.Catalog.Categories.DTOs.GetCategory;
import com.backend.Products.Catalog.Categories.DTOs.GetSubCategory;
import com.backend.Products.Catalog.Categories.SubCategory.DTOs.ResponseSubCat;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryEntity;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryRepo;
import com.backend.Products.Catalog.Featured.FeaturedEntity;
import com.backend.Products.Catalog.Material.MaterialEntity;
import com.backend.Products.Core.Product.DTOs.SellerProductResponse.PageResponse;
import com.backend.Products.Core.Product.DTOs.SellerProductResponse.ProductResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserProductService {

    private final ProductRepo productRepo;
    private final StoreAccessService storeAccessService;
    private final StoreRepo storeRepo;
    private final ProductVariantRepo variantRepo;
    private final ProductImageRepo imageRepo;
    private final CategoryRepo categoryRepo;
    private final SubCategoryRepo subCategoryRepo;

    public UserProductService(ProductRepo productRepo, StoreAccessService storeAccessService, StoreRepo storeRepo, ProductVariantRepo variantRepo, ProductImageRepo imageRepo, CategoryRepo categoryRepo, SubCategoryRepo subCategoryRepo) {
        this.productRepo = productRepo;
        this.storeAccessService = storeAccessService;
        this.storeRepo = storeRepo;
        this.variantRepo = variantRepo;
        this.imageRepo = imageRepo;
        this.categoryRepo = categoryRepo;
        this.subCategoryRepo = subCategoryRepo;
    }

    //  ============================== GetAll Product Method - ✅ ==============================

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> fetchProducts(int page, int size, String sort) {

        Long tenantId = TenantContext.requireTenantId();   // from token, not from the request
        StoreEntity store = storeAccessService.requireActive(tenantId) ;

        // ---- safe values ----
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Sort.Direction direction = "old".equalsIgnoreCase(sort)
                ? Sort.Direction.ASC     // old first
                : Sort.Direction.DESC;   // new first (default)

        // id is the second sort key, so products created at the same moment never repeat in pages
        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by(direction, "createdAt", "id"));

        // ---- Step 1: one page of products ----
        Page<ProductEntity> productPage = productRepo.fetchCustomerAllProducts(store.getId(), pageable);

        if (productPage.isEmpty()) {
            return PageResponse.from(productPage.map(p -> (ProductResponse) null));
        }

        List<Long> productIds = productPage.getContent().stream()
                .map(ProductEntity::getId)
                .toList();

        // ---- Step 2 and 3: variants and images of these products ----
        List<ProductVariantEntity> variants = variantRepo.fetchVariantsByProductIds(productIds);
        List<ProductImageEntity> images = imageRepo.fetchImagesByProductIds(productIds);

        // group them: productId -> variants, variantId -> images
        Map<Long, List<ProductVariantEntity>> variantsByProduct = variants.stream()
                .collect(Collectors.groupingBy(v -> v.getProduct().getId()));
        Map<Long, List<ProductImageEntity>> imagesByVariant = images.stream()
                .collect(Collectors.groupingBy(i -> i.getProductVariant().getId()));

        // ---- Step 4: build the nested response ----
        Page<ProductResponse> result = productPage.map(p -> {

            List<ProductResponse.VariantResponse> variantResponses =
                    variantsByProduct.getOrDefault(p.getId(), List.of()).stream()
                            .map(v -> {
                                List<ProductResponse.ImageResponse> imageResponses =
                                        imagesByVariant.getOrDefault(v.getId(), List.of()).stream()
                                                .map(i -> new ProductResponse.ImageResponse(
                                                        i.getId(),
                                                        i.getImageUrl(),
                                                        i.getIsPrimary(),
                                                        i.getSortOrder()))
                                                .toList();

                                return new ProductResponse.VariantResponse(
                                        v.getId(),
                                        new ProductResponse.NameRef(
                                                v.getAttributeValue().getId(),
                                                v.getAttributeValue().getLabel()),
                                        new ProductResponse.NameRef(
                                                v.getColor().getId(),
                                                v.getColor().getName()),
                                        v.getSku(),
                                        v.getStockQuantity(),
                                        v.getPrice(),
                                        v.getDiscount_price(),
                                        v.getActive(),
                                        imageResponses);
                            })
                            .toList();

            return new ProductResponse(
                    p.getId(),
                    p.getName(),
                    p.getSlug(),
                    p.getDescription(),
                    nameRef(p.getCategory().getId(), p.getCategory().getCategoryName()),
                    p.getSubcategory() == null ? null
                            : nameRef(p.getSubcategory().getId(), p.getSubcategory().getSubcategoryName()),
                    nameRef(p.getAttributeType().getId(), p.getAttributeType().getAttributeName()),
                    nameRef(p.getGender().getId(), p.getGender().getGender()),
                    p.getFeature() == null ? null
                            : nameRef(p.getFeature().getId(), p.getFeature().getIcon()),
                    p.getFeature() == null ? null
                            : nameRef(p.getFeature().getId(), p.getFeature().getLabel()),
                    p.getMaterial() == null ? null
                            : nameRef(p.getMaterial().getId(), p.getMaterial().getMaterialName()),
                    p.getRatings(),
                    p.getRatingCount(),
                    p.getActive(),
                    p.getCreatedAt(),
                    variantResponses);
        });

        return PageResponse.from(result);
    }

    private ProductResponse.NameRef nameRef(Long id, String name) {
        return new ProductResponse.NameRef(id, name);
    }


    //  ==============================Get Product By id Method - ✅ ==============================

    @Transactional(readOnly = true)
    public GetProduct getProductById(Long productId) {
        Long tenantId = TenantContext.getCurrentTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId) ;

        ProductEntity product = productRepo.findByIdAndStore_Id(
                        productId, store.getId())
                .orElseThrow(ProductNotFoundException::new);

        List<GetVariant> variants = variantRepo
                .findByProduct_Id(product.getId())
                .stream()
                .map(variant -> {

                    List<GetImage> images = imageRepo
                            .findByProductVariant_Id(variant.getId())
                            .stream()
                            .map(image -> new GetImage(
                                    image.getId(),
                                    image.getProductVariant().getId(),
                                    image.getImageUrl(),
                                    image.getPublicId(),
                                    image.getIsPrimary()
                            ))
                            .toList();

                    return new GetVariant(
                            variant.getId(),
                            variant.getProduct().getId(),
                            variant.getAttributeValue().getLabel(),
                            variant.getColor() != null
                                    ? variant.getColor().getName() : null,
                            variant.getColor() != null
                                    ? variant.getColor().getHexCode() : null,
                            variant.getSku(),
                            variant.getStockQuantity(),
                            variant.getPrice(),
                            variant.getDiscount_price(),
                            variant.getActive(),
                            images
                    );
                })
                .toList();

        FeaturedEntity feature = product.getFeature();
        MaterialEntity material = product.getMaterial();

        return new GetProduct(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSlug(),
                product.getCategory().getCategoryName(),
                product.getSubcategory().getSubcategoryName(),
                product.getAttributeType().getAttributeName(),
                product.getGender().getGender(),
                feature != null ? feature.getIcon() : null,
                feature != null ? feature.getLabel() : null,
                material != null ? material.getMaterialName() : null,
                product.getActive(),
                variants
        );
    }


    //  ============================== Get SubCategory for public Method - ✅ ==============================

    @Transactional(readOnly = true)
    public List<ResponseSubCat> getSubcategory(){
        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId);
        List<SubCategoryEntity> subCategory = subCategoryRepo.findByStore_IdAndActiveTrue(store.getId());

        List<ResponseSubCat> responseSubCats = subCategory.stream()
                .map(subCat ->new ResponseSubCat(
                        subCat.getId(),
                        subCat.getSubcategoryName()
                )).toList();

        return responseSubCats;
    }


}
