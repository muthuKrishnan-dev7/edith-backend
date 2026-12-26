package com.backend.Shopping.Cart.DTOs;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        List<CartItemResponse> items,
        BigDecimal mrpTotal,       // MRP total
        BigDecimal discountTotal,  // you save
        BigDecimal subtotal        // final total
) {}