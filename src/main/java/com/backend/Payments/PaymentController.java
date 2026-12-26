package com.backend.Payments;

import com.backend.Payments.DTOs.PaymentSuccessResponse;
import com.backend.Payments.DTOs.VerifyPaymentRequest;
import com.backend.Payments.Service.PaymentVerifyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentVerifyService paymentVerifyService;
    private final PaymentService paymentService;

    @PostMapping("/verify-payment")
    public ResponseEntity<PaymentSuccessResponse> verifyPayment(@Valid @RequestBody VerifyPaymentRequest req) {
        return ResponseEntity.ok(paymentVerifyService.verifyAndMarkPaid(req));
    }

    @PostMapping("/cancel/{razorpayOrderId}")
    public void cancel(@PathVariable String razorpayOrderId) {
        paymentService.cancelPayment(razorpayOrderId);
    }

    @PostMapping("/fail/{razorpayOrderId}")
    public void fail(@PathVariable String razorpayOrderId,
                     @RequestBody Map<String, String> body) {
        paymentService.failPayment(razorpayOrderId, body.get("reason"));
    }

}
