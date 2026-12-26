package com.backend.Orders.Orders.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AdminGetOrderDetails(
        long id,
        String orderNumber,
        long userId,
        String customerName,
        OrderStatus orderStatus,
        OrderPayment orderPayment,
        LocalDateTime createdAt,
        List<OrderedItem> items,
        OrderAddress address

) {
    public record OrderPayment(
            String transactionId,
            String paymentMethod,
            String paymentStatus,
            BigDecimal subtotal,
            BigDecimal discount,
            BigDecimal shippingCharge,
            BigDecimal taxAmount,
            BigDecimal total
//            String hsnCode,          // ===== Not now
//            String taxRate,          // ===== Not now
//            String invoiceNumber,    // ===== Not now
//            String invoiceDate       // ===== Not now
    ){}

    public  record OrderStatus(
            String whatsappStatus,
            String customerNote,
            String orderStatus,
            List<String> nextStatuses
    ){}

    public record OrderedItem(
            long orderItemId,
            String productName,
            String productSize,
            String productColor,
            String productImage,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal,
            String sku
    ) {}

    public record OrderAddress(
            String label,
            String phone,
            String alternatePhone,
            String email,
            String addressLine1,
            String addressLine2,
            String city,
            String district,
            String pincode,
            String state,
            String country
    ){}
}
