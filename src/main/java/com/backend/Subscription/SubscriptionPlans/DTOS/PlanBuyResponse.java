package com.backend.Subscription.SubscriptionPlans.DTOS;

import java.math.BigDecimal;

public record PlanBuyResponse(
        String orderId,
        String keyId,
        BigDecimal amount,
        String currency
) {}