package com.backend.Shopping.Cart.DTOs;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        Long variantId,
        Long productId,
        String name,
        String size,
        String color,
        String imgUrl,
        BigDecimal mrp,
        BigDecimal price,
        int quantity,
        int stock,
        BigDecimal mrpLineTotal,
        BigDecimal lineTotal
){}