package com.backend.Products.Core.Product.DTOs.UserProductResponse;

import java.util.List;

public record GetProduct(
        Long productId,
        String name,
        String description,
        String slug,
        String categoryName,
        String subcategoryName,
        String attributeName,
        String genderName,
        String featureIcon,
        String featureLabel,
        String materialName,
        Boolean active,
        List<GetVariant> variants
) {
}
