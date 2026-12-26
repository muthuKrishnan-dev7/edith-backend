package com.backend.Orders.Orders.Controller;

import com.backend.Orders.DTOs.RequestOrder.OrderCreationRequest;
import com.backend.Orders.DTOs.ResponseOrder.OrderCreationResponse;
import com.backend.Orders.Orders.Services.OrdersService;
import com.backend.Razorpay.RazorpayService;
import com.backend.Razorpay.RazorpayWebhookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public/order")
@RequiredArgsConstructor
public class OrdersController {

    private final OrdersService ordersService;
    private final RazorpayService razorpayService;
    private final RazorpayWebhookService webhookService;

    @PostMapping("/create-order")
    public ResponseEntity<OrderCreationResponse> createOrder(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody OrderCreationRequest request) {

        return ResponseEntity.ok(ordersService.createOrder(idempotencyKey, request));
    }

    @PostMapping("/webhook/razorpay/{storeId}")
    public ResponseEntity<Void> webhook(@PathVariable Long storeId,
                                        @RequestHeader(value = "X-Razorpay-Signature", required = false) String sig,
                                        @RequestBody String rawBody) {
        if (!razorpayService.verifyWebhook(storeId, rawBody, sig))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        webhookService.handle(storeId, rawBody);
        return ResponseEntity.ok().build();
    }

}
