package com.backend.Products.Core.Product.DTOs.UserProductResponse;

import java.math.BigDecimal;
import java.util.List;

public record GetVariant(
        Long variantId,
        Long productId,
        String attributeValueName,
        String colorName,
        String hexcode,
        String sku,
        Integer stockQuantity,
        BigDecimal price,
        BigDecimal discount_price,
        Boolean active,
        List<GetImage> images
) {
}
