package com.backend.Products.Core.Product.DTOs.GetRequest;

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
        List<GetImage> images
) {
}
