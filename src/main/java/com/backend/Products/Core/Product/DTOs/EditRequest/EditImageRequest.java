package com.backend.Products.Core.Product.DTOs.EditRequest;

public record EditImageRequest(
        Long imgId,
        String imageUrl,
        String publicId
) {
}
