package com.backend.Orders.DTOs.CustomerOrder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record GetOrder(
        Long orderId, String orderNumber, String orderStatus, String paymentStatus,
        String paymentMethod, LocalDateTime createdAt, String currency,
        BigDecimal subTotal, BigDecimal discountTotal, BigDecimal taxAmount,
        BigDecimal shippingAmount, BigDecimal platformFee, BigDecimal grandTotal,
        String trackingNumber, String courierName, LocalDate estimatedDeliveryDate,
        String sellerWhatsapp, List<Item> items, Address address) {

    public record Item(Long productId, Long variantId, String productName, String productColor,
                       String productSize, String imageUrl, BigDecimal unitPrice,
                       BigDecimal discountAmount, Integer quantity, BigDecimal lineTotal) {}

    public record Address(String recipientName, String phone, String addressLine1, String addressLine2,
                          String city, String district, String state, String pincode, String country) {}

    public record Summary(Long orderId, String orderNumber, String orderStatus, LocalDateTime createdAt,
                          BigDecimal grandTotal, String currency, int itemCount, Item firstItem) {}
}