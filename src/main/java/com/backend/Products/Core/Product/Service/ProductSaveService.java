package com.backend.Products.Core.Product.Service;

import com.backend.Cloudinary.DTOs.UploadResult;
import com.backend.Common.Services.StoreAccessService;
import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Exception.Custom.Product.*;
import com.backend.Exception.Custom.Store.StoreNotFoundException;
import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Products.Catalog.Attributes.AttributeType.AttributeTypeEntity;
import com.backend.Products.Catalog.Attributes.AttributeType.AttributeTypeRepo;
import com.backend.Products.Catalog.Attributes.AttributeValues.AttributeValuesEntity;
import com.backend.Products.Catalog.Attributes.AttributeValues.AttributeValuesRepo;
import com.backend.Products.Catalog.Categories.Category.CategoryEntity;
import com.backend.Products.Catalog.Categories.Category.CategoryRepo;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryEntity;
import com.backend.Products.Catalog.Categories.SubCategory.SubCategoryRepo;
import com.backend.Products.Catalog.Color.ColorEntity;
import com.backend.Products.Catalog.Color.ColorRepo;
import com.backend.Products.Catalog.Featured.FeaturedEntity;
import com.backend.Products.Catalog.Featured.FeaturedRepo;
import com.backend.Products.Catalog.Gender.GenderEntity;
import com.backend.Products.Catalog.Gender.GenderRepo;
import com.backend.Products.Catalog.Material.MaterialEntity;
import com.backend.Products.Catalog.Material.MaterialRepo;
import com.backend.Products.Core.Product.DTOs.AddProductRequest.AddProductRequest;
import com.backend.Products.Core.Product.DTOs.AddProductRequest.ImageRequest;
import com.backend.Products.Core.Product.DTOs.AddProductRequest.VariantRequest;
import com.backend.Products.Core.Product.ProductEntity;
import com.backend.Products.Core.Product.ProductRepo;
import com.backend.Products.Core.ProductImages.ProductImageEntity;
import com.backend.Products.Core.ProductImages.ProductImageRepo;
import com.backend.Products.Core.ProductVariant.ProductVariantEntity;
import com.backend.Products.Core.ProductVariant.ProductVariantRepo;
import com.backend.Store.Store.StoreEntity;
import com.backend.Store.Store.StoreRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductSaveService {

    private final ProductRepo repo;
    private final ProductVariantRepo variantRepo;
    private final ProductImageRepo imageRepo;
    private final StoreRepo storerepo;
    private final StoreAccessService storeAccessService;
    private final CategoryRepo categoryrepo;
    private final SubCategoryRepo subCategoryRepo;
    private final FeaturedRepo featureRepo;
    private final GenderRepo genderRepo;
    private final AttributeTypeRepo attributeTypeRepo;
    private final AttributeValuesRepo attributeValuesRepo;
    private final MaterialRepo materialRepo;
    private final ColorRepo colorRepo;

    @Transactional
    public ApiResponseMsg saveProduct(AddProductRequest request, List<UploadResult> uploaded) {

        Long tenantId = TenantContext.requireTenantId();
        StoreEntity store = storeAccessService.requireActive(tenantId); // this method checks the store is active/not & return entity

        // ---------- 1. Product ----------
        ProductEntity product = new ProductEntity();
        product.setStore(store);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setSlug(generateSlug(request.name(), store.getId()));

        CategoryEntity category = categoryrepo.findById(request.categoryId())
                .orElseThrow(CategoryNotFoundException::new);
        product.setCategory(category);

        SubCategoryEntity subCategory = null;
        if (request.subcategoryId() != null) {
            subCategory = subCategoryRepo.findById(request.subcategoryId())
                    .orElseThrow(SubCategoryNotFoundException::new);
            if (!subCategory.getCategory().getId().equals(request.categoryId())) {
                throw new IllegalArgumentException("Subcategory does not belong to the selected category.");
            }
        }
        product.setSubcategory(subCategory);

        AttributeTypeEntity attributeType = attributeTypeRepo.findById(request.attributeId())
                .orElseThrow(AttributeTypeNotFoundException::new);
        product.setAttributeType(attributeType);

        GenderEntity gender = genderRepo.findById(request.gender())
                .orElseThrow(GenderNotFoundException::new);
        product.setGender(gender);

        FeaturedEntity feature = null;
        if (request.featured() != null) {
            feature = featureRepo.findById(request.featured())
                    .orElseThrow(FeatureNotFoundException::new);
        }
        product.setFeature(feature);

        MaterialEntity material = null;
        if (request.material() != null) {
            material = materialRepo.findById(request.material())
                    .orElseThrow(MaterialNotFoundException::new);
        }
        product.setMaterial(material);

        product.setActive(request.active());
        repo.save(product);

        // ---------- 2. Variants and images ----------
        List<ProductVariantEntity> variants = new ArrayList<>();
        List<ProductImageEntity> images = new ArrayList<>();
        Set<String> seen = new HashSet<>(); // to catch duplicate color + size

        for (VariantRequest v : request.variants()) {

            // duplicate check
            String key = v.color() + "-" + v.attributeValue();
            if (!seen.add(key)) {
                throw new IllegalArgumentException("Duplicate variant (same color and size).");
            }

            // price and stock checks
            if (v.price() == null || v.price().signum() <= 0) {
                throw new IllegalArgumentException("Price must be greater than 0.");
            }
            if (v.stockQuantity() == null || v.stockQuantity() < 0) {
                throw new IllegalArgumentException("Stock quantity must be 0 or more.");
            }
            if (v.discount_price() != null) {
                if (v.discount_price().signum() <= 0) {
                    throw new IllegalArgumentException("Offer price must be greater than 0.");
                }
                if (v.discount_price().compareTo(v.price()) > 0) {
                    throw new IllegalArgumentException("Offer price cannot be greater than price.");
                }
            }

            ProductVariantEntity variant = new ProductVariantEntity();
            variant.setProduct(product);

            AttributeValuesEntity attributeValue = attributeValuesRepo.findById(v.attributeValue())
                    .orElseThrow(AttributeValueNotFoundException::new);
            if (!attributeValue.getAttributeType().getId().equals(attributeType.getId())) {
                throw new IllegalArgumentException("Attribute value does not match the attribute type.");
            }
            variant.setAttributeValue(attributeValue);

            ColorEntity color = colorRepo.findById(v.color())
                    .orElseThrow(ColorNotFoundException::new);
            if (!color.getStore().getId().equals(store.getId())) {
                throw new IllegalArgumentException("This color does not belong to your store.");
            }
            variant.setColor(color);

            variant.setSku(generateSku(store, product, v));
            variant.setStockQuantity(v.stockQuantity());
            variant.setPrice(v.price());
            variant.setDiscount_price(v.discount_price() != null ? v.discount_price() : v.price());

            // images: take the uploaded url and publicId using fileIndex
            for (ImageRequest img : v.images()) {
                UploadResult up = uploaded.get(img.fileIndex());
                ProductImageEntity image = new ProductImageEntity();
                image.setImageUrl(up.url());
                image.setPublicId(up.publicId());
                image.setIsPrimary(img.isPrimary());
                image.setSortOrder(img.sortOrder());
                image.setProduct(product);
                image.setProductVariant(variant);;
                images.add(image);
            }
            variants.add(variant);
        }

        variantRepo.saveAll(variants);
        imageRepo.saveAll(images);

        return new ApiResponseMsg("Product added successfully.");
    }


    //  ============================== Common Methods for Slug and Sku ==============================

    // Example: S5-P120-C3-V7  (store 5, product 120, color 3, size value 7)
    private String generateSku(StoreEntity store, ProductEntity product, VariantRequest v) {
        return "S" + store.getId()
                + "-P" + product.getId()
                + "-C" + v.color()
                + "-V" + v.attributeValue();
    }

    private String generateSlug(String name, Long storeId) {
        String base = toSlug(name);
        String slug = base;
        int counter = 2;

        while (repo.existsByStoreIdAndSlug(storeId, slug)) {
            slug = base + "-" + counter;
            counter++;
        }
        return slug;
    }

    private String toSlug(String name) {
        String slug = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")            // remove accents
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")       // anything else becomes "-"
                .replaceAll("(^-+|-+$)", "");        // remove "-" at start and end

        if (slug.length() > 100) {
            slug = slug.substring(0, 100).replaceAll("-+$", "");
        }
        if (slug.isEmpty()) {
            slug = "product";                        // name had only symbols or Tamil letters
        }
        return slug;
    }
}