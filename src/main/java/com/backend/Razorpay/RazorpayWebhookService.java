package com.backend.Razorpay;

import com.backend.Payments.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class RazorpayWebhookService {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    // @Transactional vendaam: markPaid / markFailed la already irukku
    public void handle(Long storeId, String rawBody) {
        JsonNode root = objectMapper.readTree(rawBody);
        String event = root.path("event").asText("");

        JsonNode payment = root.path("payload").path("payment").path("entity");
        String rzpOrderId = payment.path("order_id").asText(null);
        if (rzpOrderId == null) return;

        switch (event) {
            case "payment.captured", "order.paid" ->
                    paymentService.markPaid(storeId, rzpOrderId,
                            payment.path("id").asText(),
                            payment.path("amount").asLong(),
                            payment.path("method").asText(null));
            case "payment.failed" ->
                    paymentService.markFailed(storeId, rzpOrderId,
                            payment.path("error_description").asText("Payment failed"));
            default -> { }
        }
    }
}