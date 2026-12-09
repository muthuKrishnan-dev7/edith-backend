package com.backend.Products.Core.Product.DTOs.EditProductRequest;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record EditVariantRequest(
        @NotNull(message = "Variant Id cannot be null")
        Long variantId,
        Integer stockQuantity,       // null = maathala
        BigDecimal price,            // price maathina price + discountPrice rendum anuppum
        BigDecimal discountPrice,
        Boolean active               // null = maathala
) {
}
