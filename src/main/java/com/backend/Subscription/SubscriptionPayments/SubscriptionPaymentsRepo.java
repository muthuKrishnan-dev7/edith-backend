package com.backend.Subscription.SubscriptionPayments;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubscriptionPaymentsRepo extends JpaRepository<SubscriptionPaymentsEntity, Long > {
}
