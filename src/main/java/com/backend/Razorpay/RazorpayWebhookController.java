package com.backend.Razorpay;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class RazorpayWebhookController {

    private final RazorpayService razorpayService;
    private final RazorpayWebhookService webhookService;

    @PostMapping("/api/v1/public/webhook/razorpay/{storeId}")
    public ResponseEntity<Void> webhook(@PathVariable Long storeId,
                                        @RequestHeader(value = "X-Razorpay-Signature", required = false) String sig,
                                        @RequestBody String rawBody) {
        if (!razorpayService.verifyWebhook(storeId, rawBody, sig))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        webhookService.handle(storeId, rawBody);
        return ResponseEntity.ok().build();
    }
}