package com.backend.Products.Core.Product.DTOs.UserProductResponse;

import java.util.List;

public record GetProductResponse(
        List<GetProduct> product
) {
}
