package com.backend.Orders.DTOs.ResponseOrder;

public record OrderCreationResponse(
        String orderId,
        String orderNumber,
        String paymentStatus,
        String razorpayOrderId,
        String keyId,
        String amount,
        String currency
) {
}
