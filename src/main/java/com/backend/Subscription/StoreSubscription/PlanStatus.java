package com.backend.Subscription.StoreSubscription;

public enum PlanStatus {
    UPCOMING,   // paid, waiting for the current plan to end
    ACTIVE,     // running now
    EXPIRED,    // end_date passed
    CANCELLED   // stopped by the seller or by you
}
