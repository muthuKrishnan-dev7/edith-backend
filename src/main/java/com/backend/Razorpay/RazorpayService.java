package com.backend.Razorpay;

import com.backend.Store.StorePaymentSetting.DTOs.RzpCreds;
import com.backend.Store.StorePaymentSetting.StorePaymentCredentialsService;
import com.razorpay.*;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class RazorpayService {

    public record PaymentInfo(long amountPaise, String method, String orderId) {}

    private final StorePaymentCredentialsService credentialsService;
    private final Map<String, RazorpayClient> clients = new ConcurrentHashMap<>();

    private RazorpayClient clientFor(RzpCreds c) {
        // key + secret rendum cache key la irukku, seller secret maathina new client
        String cacheKey = c.keyId() + ":" + Integer.toHexString(c.keySecret().hashCode());
        return clients.computeIfAbsent(cacheKey, k -> {
            try {
                return new RazorpayClient(c.keyId(), c.keySecret());
            } catch (RazorpayException e) {
                throw new IllegalStateException("Razorpay client init failed");
            }
        });
    }

    public String createOrder(Long storeId, long amountInPaise, String currency, String receipt) {
        RzpCreds creds = credentialsService.getCreds(storeId);
        try {
            JSONObject req = new JSONObject();
            req.put("amount", amountInPaise);
            req.put("currency", currency);
            req.put("receipt", receipt);
            Order o = clientFor(creds).orders.create(req);
            return o.get("id").toString();
        } catch (RazorpayException e) {
            throw new IllegalStateException("Razorpay order creation failed: " + e.getMessage(), e);
        }
    }

    public boolean verifyPaymentSignature(Long storeId, String orderId, String paymentId, String signature) {
        RzpCreds creds = credentialsService.getCreds(storeId);
        try {
            JSONObject a = new JSONObject();
            a.put("razorpay_order_id", orderId);
            a.put("razorpay_payment_id", paymentId);
            a.put("razorpay_signature", signature);
            return Utils.verifyPaymentSignature(a, creds.keySecret());
        } catch (RazorpayException e) {
            throw new IllegalStateException("Razorpay order creation failed: " + e.getMessage(), e);
        }
    }

    public boolean verifyWebhook(Long storeId, String rawBody, String signatureHeader) {
        RzpCreds creds = credentialsService.getCreds(storeId);
        if (creds.webhookSecret() == null || signatureHeader == null) return false;
        try {
            return Utils.verifyWebhookSignature(rawBody, signatureHeader, creds.webhookSecret());
        } catch (RazorpayException e) {
            return false;
        }
    }

    public PaymentInfo fetchPayment(Long storeId, String paymentId) {
        try {
            Payment pay = clientFor(credentialsService.getCreds(storeId)).payments.fetch(paymentId);
            Object amount = pay.get("amount");
            Object method = pay.has("method") ? pay.get("method") : null;
            Object orderId = pay.has("order_id") ? pay.get("order_id") : null;
            return new PaymentInfo(
                    ((Number) amount).longValue(),
                    method == null ? null : method.toString(),
                    orderId == null ? null : orderId.toString());
        } catch (RazorpayException e) {
            throw new IllegalStateException("Payment fetch failed");
        }
    }
}