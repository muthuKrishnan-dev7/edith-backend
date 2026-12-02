package com.backend.Common.Enums;

import lombok.Getter;

@Getter
public enum PaymentStatus {

    PENDING("Pending", false),
    PAID("Paid", true),
    FAILED("Failed", false),
    REFUNDED("Refunded", false),
    PARTIALLY_REFUNDED("Partially refunded", false);

    private final String displayName;
    private final boolean successful; // money received at some point

    PaymentStatus(String displayName, boolean successful) {
        this.displayName = displayName;
        this.successful = successful;
    }

}