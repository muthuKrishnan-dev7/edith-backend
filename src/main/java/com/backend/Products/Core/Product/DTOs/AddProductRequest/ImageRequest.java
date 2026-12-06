package com.backend.Products.Core.Product.DTOs.AddProductRequest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

public record ImageRequest(
        @NotNull(message = "Image file index is required.")
        @Min(value = 0, message = "File index cannot be negative.")
        Integer fileIndex,   // images list la entha file nu point pannum
        @NotNull(message = "Primary flag is required.")
        Boolean isPrimary,
        @NotNull(message = "Image sort order is required.")
        @Min(value = 1, message = "Sort order must be 1 or more.")
        Integer sortOrder
) {
}
