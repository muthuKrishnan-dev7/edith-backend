package com.backend.Products.Core.Product.Service;

import com.backend.Cloudinary.CloudinaryMediaService;
import com.backend.Cloudinary.DTOs.UploadResult;
import com.backend.Exception.Custom.Product.*;
import com.backend.Common.DTOs.ApiResponseMsg;
import com.backend.Products.Catalog.Featured.FeaturedRepo;
import com.backend.Products.Core.Product.DTOs.AddProductRequest.AddProductRequest;
import com.backend.Products.Core.Product.DTOs.AddProductRequest.ImageRequest;
import com.backend.Products.Core.Product.DTOs.AddProductRequest.VariantRequest;
import com.backend.Products.Core.Product.DTOs.EditProductRequest.EditProductRequest;
import com.backend.Products.Core.Product.DTOs.EditProductRequest.EditVariantRequest;
import com.backend.Products.Core.Product.DTOs.SellerProductResponse.*;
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
import com.backend.Core.TenantResolve.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.Pageable;



@Service
public class ProductService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB
    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    private final ProductRepo repo;
    private final CloudinaryMediaService mediaService;
    private final ProductSaveService productSaveService;
    private final ProductVariantRepo variantRepo;
    private final ProductImageRepo imageRepo;
    private final StoreRepo storerepo;
    private final FeaturedRepo featureRepo;

    public ProductService(ProductRepo repo, CloudinaryMediaService mediaService, ProductSaveService productSaveService, ProductVariantRepo variantRepo, ProductImageRepo imageRepo, StoreRepo storerepo, FeaturedRepo featureRepo) {
        this.repo = repo;
        this.mediaService = mediaService;
        this.productSaveService = productSaveService;
        this.variantRepo = variantRepo;
        this.imageRepo = imageRepo;
        this.storerepo = storerepo;
        this.featureRepo = featureRepo;
    }


//  ============================== Add Product Method ==============================

    public ApiResponseMsg addProduct(AddProductRequest request, List<MultipartFile> files) {

        Long tenantId = TenantContext.requireTenantId();

        // STEP 1: Check everything we can BEFORE uploading
        checkFiles(files);
        checkImageMapping(request, files.size());

        // STEP 2: Upload all images to Cloudinary, one by one
        String folder = "stores/" + tenantId + "/products";
        List<UploadResult> uploaded = new ArrayList<>();

        try {
            for (MultipartFile file : files) {
                uploaded.add(mediaService.upload(file, folder));
            }

            // STEP 3: Save the product in DB (this has its own transaction)
            return productSaveService.saveProduct(request, uploaded);

        } catch (RuntimeException e) {
            // Upload failed in the middle OR product save failed:
            // delete whatever is already uploaded, then pass the error on.
            mediaService.deleteAll(uploaded);
            throw e;
        }
    }

    // Check the files themselves: not empty, size, type
    private void checkFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("Please add at least 1 image.");
        }
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("One of the images is empty.");
            }
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new IllegalArgumentException("Each image must be 5 MB or less.");
            }
            if (!ALLOWED_TYPES.contains(file.getContentType())) {
                throw new IllegalArgumentException("Only JPG, PNG and WEBP images are allowed.");
            }
        }
    }

    // Check that each variant's fileIndex points to a real file
    private void checkImageMapping(AddProductRequest request, int fileCount) {
        Set<Integer> usedIndexes = new HashSet<>();

        for (VariantRequest variant : request.variants()) {
            List<ImageRequest> images = variant.images();

            if (images.size() > 2) {
                throw new IllegalArgumentException("Each variant can have maximum 2 images.");
            }

            int primaryCount = 0;
            for (ImageRequest img : images) {
                if (img.fileIndex() >= fileCount) {
                    throw new IllegalArgumentException("Image file index is wrong.");
                }
                if (!usedIndexes.add(img.fileIndex())) {
                    throw new IllegalArgumentException("Same image file is used twice.");
                }
                if (Boolean.TRUE.equals(img.isPrimary())) {
                    primaryCount++;
                }
            }
            if (primaryCount != 1) {
                throw new IllegalArgumentException("Each variant must have exactly 1 primary image.");
            }
        }

        // every uploaded file must be used by some variant, otherwise it would be wasted
        if (usedIndexes.size() != fileCount) {
            throw new IllegalArgumentException("Some uploaded images are not linked to any variant.");
        }
    }



//  ============================== Edit Product Method ==============================

    @Transactional
    public ApiResponseMsg editProduct(EditProductRequest request) {
        Long tenantId = TenantContext.requireTenantId();

        ProductEntity product = repo.findByIdAndStore_Id(request.productId(), tenantId)
                .orElseThrow(ProductNotFoundException::new);

        product.setDescription(request.description());
        product.setActive(request.active());
        product.setFeature(request.featured() == null ? null
                : featureRepo.findById(request.featured())
                .orElseThrow(FeatureNotFoundException::new));

        for (EditVariantRequest v : request.variants()) {
            ProductVariantEntity variant = variantRepo
                    .findByIdAndProduct_Id(v.VariantId(), product.getId())
                    .orElseThrow(ProductVariantNotFoundException::new);

            validatePricing(v.price(), v.discountPrice(), v.stockQuantity());
            variant.setPrice(v.price());
            variant.setDiscount_price(v.discountPrice());
            variant.setStockQuantity(v.stockQuantity());
            variant.setActive(v.active());
        }
        return new ApiResponseMsg("Product updated successfully.");
    }


//  ============================== GetAll Product Method ==============================

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> fetchProducts(int page, int size, String sort) {

        Long storeId = TenantContext.requireTenantId();   // from token, not from the request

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
        Page<ProductEntity> productPage = repo.fetchSellerAllProducts(storeId, pageable);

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

    public GetProduct getProductById(Long productId) {
        Long tenantId = TenantContext.getCurrentTenantId();
        StoreEntity store = storerepo.findById(tenantId)
                .orElseThrow(() ->
                        new RuntimeException("Store not found or inactive."));

        ProductEntity product = repo.findByIdAndStore_Id(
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
                            images
                    );
                })
                .toList();

        return new GetProduct(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSlug(),
                product.getCategory().getCategoryName(),
                product.getSubcategory().getSubcategoryName(),
                product.getAttributeType().getAttributeName(),
                product.getGender().getGender(),
                product.getFeature().getIcon(),
                product.getFeature().getLabel(),
                product.getMaterial().getMaterialName(),
                product.getActive(),
                variants
        );
    }


//  ============================== Delete Product Method ==============================

    @Transactional
    public ApiResponseMsg deleteVariant(Long productId, Long variantId) {
        Long tenantId = TenantContext.requireTenantId();

        ProductEntity product = repo.findByIdAndStore_Id(productId, tenantId)
                .orElseThrow(ProductNotFoundException::new);
        ProductVariantEntity variant = variantRepo.findByIdAndProduct_Id(variantId, productId)
                .orElseThrow(ProductVariantNotFoundException::new);
        List<ProductImageEntity> image = imageRepo.findByProductVariant_Id(variant.getId());

        LocalDateTime purgeAt = LocalDateTime.now().plusDays(50); // config, 10

        long remaining = variantRepo.countByProduct_Id(productId); // ithu active variants mattum
        variant.setDeletedAt(purgeAt);
        variant.setActive(false);
        for (ProductImageEntity img : image) {
            img.setDeletedAt(purgeAt);
        }
        if (remaining <= 1) {
            product.setDeletedAt(purgeAt);   // last variant, product-um
            product.setActive(false);
        }
        return new ApiResponseMsg("Variant deleted.");
    }

    @Transactional
    public ApiResponseMsg deleteProduct(Long productId) {
        Long tenantId = TenantContext.requireTenantId();

        ProductEntity product = repo.findByIdAndStore_Id(productId, tenantId)
                .orElseThrow(ProductNotFoundException::new);
        List<ProductVariantEntity> variant = variantRepo.findByProduct_Id(product.getId());

        LocalDateTime purgeAt = LocalDateTime.now().plusDays(50); // config, 10

        for(ProductVariantEntity var : variant){
            if(var.getDeletedAt() == null){
                List<ProductImageEntity> image = imageRepo.findByProductVariant_Id(var.getId());
                for(ProductImageEntity img : image){
                    img.setDeletedAt(purgeAt);
                }
                var.setDeletedAt(purgeAt);
                var.setActive(false);
            }
        }
        product.setDeletedAt(purgeAt);
        product.setActive(false);

        return new ApiResponseMsg("Product deleted successfully.");
    }





    //  ============================== Validate the Pricing ==============================

    private void validatePricing(BigDecimal price, BigDecimal discountPrice, Integer stock) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("Stock quantity must be 0 or more");
        }
        if (discountPrice != null) {
            if (discountPrice.signum() <= 0) {
                throw new IllegalArgumentException("Offer price must be greater than 0");
            }
            if (discountPrice.compareTo(price) > 0) {
                throw new IllegalArgumentException("Offer price cannot be greater than price");
            }
        }
    }




}
