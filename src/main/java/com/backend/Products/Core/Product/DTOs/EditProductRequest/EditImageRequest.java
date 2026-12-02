package com.backend.Products.Core.Product.DTOs.EditProductRequest;

public record EditImageRequest(
        Long imgId,
        String imageUrl,
        String publicId
) {
}
