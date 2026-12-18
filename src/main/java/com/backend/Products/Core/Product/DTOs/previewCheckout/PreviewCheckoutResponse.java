package com.backend.Products.Core.Product.DTOs.previewCheckout;

import java.math.BigDecimal;
import java.util.List;

public record PreviewCheckoutResponse(
        List<Item> items,
        Summary summary
) {
    public record Item(
            Long productId,
            Long variantId,
            String name,
            String size,
            String color,
            String imageUrl,
            BigDecimal unitPrice,   // what the customer pays for 1 piece
            BigDecimal mrp,         // original price before the discount
            Integer qty,            // the quantity that was asked for
            Integer stock,
            BigDecimal lineTotal,   // unitPrice x qty
            boolean available,      // false: inactive, deleted, or qty is more than stock
            String message          // null when available, otherwise for example "Only 3 left"
    ) {}

    public record Summary(
            BigDecimal mrpTotal,        // sum of mrp x qty, before any offer
            BigDecimal savings,         // mrpTotal - subtotal: shown as "You saved", NOT subtracted again
            BigDecimal savingsPercent,  // savings as a percentage of mrpTotal
            BigDecimal subtotal,        // sum of lineTotal (the offer price is already inside)
            BigDecimal discount,        // EXTRA discount such as a coupon (0 for now)
            BigDecimal shipping,
            BigDecimal tax,
            BigDecimal total            // subtotal - discount + shipping + tax
    ) {}
}