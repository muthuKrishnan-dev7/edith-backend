package com.backend.Products.Core.Product.DTOs.GetRequest;

public record GetImage(
        Long id,
        Long productVariantId,
        String imageUrl,
        String publicId,
        Boolean isPrimary
) {
}
