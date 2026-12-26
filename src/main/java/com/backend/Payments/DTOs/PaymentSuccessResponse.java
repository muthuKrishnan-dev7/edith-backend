package com.backend.Payments.DTOs;

import java.util.List;

public record PaymentSuccessResponse(
        String orderId,
        String orderNumber,
        String paymentStatus,
        String paymentMethod,
        String paymentId,
        String amount,          // rupees, e.g. "1044.00"
        String currency,
        String recipientName,
        String addressLine,     // formatted single line
        List<Item> items
) {
    public record Item(String name, String color, String size, int qty, String lineTotal) {}
}