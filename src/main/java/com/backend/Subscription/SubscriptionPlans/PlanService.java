package com.backend.Subscription.SubscriptionPlans;

import com.backend.Subscription.SubscriptionPlans.DTOS.PlanBuyRequest;
import com.backend.Subscription.SubscriptionPlans.DTOS.PlanBuyResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanService {

    private final SubscriptionPlanRepo planRepo;

    public PlanService(SubscriptionPlanRepo planRepo) {
        this.planRepo = planRepo;
    }

//    @Transactional(readOnly = true)
//    public PlanBuyResponse buyPlan(PlanBuyRequest request, Long userId) {
//        Long UserId = userId;
//    }
}
