package com.backend.Products.Core.Product.DTOs.SellerProductResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String slug,
        String description,
        NameRef category,
        NameRef subcategory,      // can be null
        NameRef attributeType,
        NameRef gender,
        NameRef featureIcon,
        NameRef featureLabel,// can be null
        NameRef material,         // can be null
        BigDecimal ratings,
        Long ratingCount,
        Boolean active,
        LocalDateTime createdAt,
        List<VariantResponse> variants
) {
    public record NameRef(Long id, String name) {}

    public record VariantResponse(
            Long id,
            NameRef attributeValue,
            NameRef color,
            String sku,
            Integer stockQuantity,
            BigDecimal price,
            BigDecimal discountPrice,
            Boolean active,
            List<ImageResponse> images
    ) {}

    public record ImageResponse(
            Long id,
            String imageUrl,
            Boolean isPrimary,
            Integer sortOrder
    ) {}
}