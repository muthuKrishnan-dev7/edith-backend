package com.backend.Products.Core.Product.DTOs.EditProductRequest;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record EditProductRequest(
        @NotNull(message = "Product Id cannot by null")
        Long productId,
        String description,
        Long featured,
        Boolean active,
        List<EditVariantRequest> variants
) {
}
