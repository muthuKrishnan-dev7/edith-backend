package com.backend.Store.StoreCommerce.DTOs;

import java.math.BigDecimal;

public record AddStoreCommerce(
        Boolean WhatsappEnabled,
        String currencyCode,
        String currencySymbol,
        Boolean codEnabled,
        Boolean onlinePaymentEnabled,
        Boolean shippingChargeEnabled,
        BigDecimal shippingCharge,
        Boolean freeShippingEnabled,
        BigDecimal freeShippingAbove,
        Boolean taxEnabled,
        String taxName,
        BigDecimal taxPercentage,
        Integer deliveryMinDays,
        Integer deliveryMaxDays,
        Boolean returnEnabled,
        Integer returnWindowDays,
        Boolean refundEnabled,
        Integer refundProcessingDays
) {
}
