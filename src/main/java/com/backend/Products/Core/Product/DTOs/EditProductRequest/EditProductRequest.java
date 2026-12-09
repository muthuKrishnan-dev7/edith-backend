package com.backend.Products.Core.Product.DTOs.EditProductRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record EditProductRequest(
        @NotNull(message = "Product Id cannot be null")
        Long productId,
        String description,          // null = maathala
        Boolean active,              // null = maathala
        Boolean featureChanged,      // true na feature maathanum
        Long featured,               // featureChanged = true, idhu null na feature remove
        @Valid List<EditVariantRequest> variants   // null / empty = variants maathala
) {
}