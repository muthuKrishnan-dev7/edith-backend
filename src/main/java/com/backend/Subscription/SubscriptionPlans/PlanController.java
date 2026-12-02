package com.backend.Subscription.SubscriptionPlans;

import com.backend.Subscription.SubscriptionPlans.DTOS.PlanBuyRequest;
import com.backend.Subscription.SubscriptionPlans.DTOS.PlanBuyResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptionplan")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

//    @PostMapping("/buyplan")
//    public ResponseEntity<PlanBuyResponse> buyPlan(@RequestBody PlanBuyRequest request, @AuthenticationPrincipal Long userId) {
//        PlanBuyResponse response = planService.buyPlan(request, userId);
//        return ResponseEntity.ok().body(response);
//    }
}
