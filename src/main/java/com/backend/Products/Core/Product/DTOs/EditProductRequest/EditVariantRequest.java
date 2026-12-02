package com.backend.Products.Core.Product.DTOs.EditProductRequest;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record EditVariantRequest(
        @NotNull(message = "ProductVariant Id cannot by null")
        Long VariantId,
        Integer stockQuantity,
        BigDecimal price,
        BigDecimal discountPrice,
        Boolean active
) {
}
