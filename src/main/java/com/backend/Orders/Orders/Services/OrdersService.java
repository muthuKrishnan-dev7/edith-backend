package com.backend.Orders.Orders.Services;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Orders.DTOs.RequestOrder.OrderCreationRequest;
import com.backend.Orders.DTOs.ResponseOrder.OrderCreationResponse;
import com.backend.Orders.Enums.OrderStatus;
import com.backend.Orders.Enums.PaymentStatus;
import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Orders.Orders.OrdersRepo;
import com.backend.Orders.OrdersSupportServices.OrderPersistenceService;
import com.backend.Razorpay.RazorpayService;
import com.backend.Store.StorePaymentSetting.StorePaymentCredentialsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdersService {

    private static final int MAX_ATTEMPTS = 3;

    private final OrdersRepo ordersRepository;
    private final OrderPersistenceService persistence;
    private final RazorpayService razorpayService;
    private final ObjectMapper objectMapper;
    private final StorePaymentCredentialsService credentialsService;

    public OrderCreationResponse createOrder(String idempotencyKey, OrderCreationRequest req) {
        validateKey(idempotencyKey);

        Long storeId = TenantContext.requireTenantId();
        Long userId = (Long) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        String hash = hashOf(req);

        OrdersEntity order = ordersRepository
                .findByStoreIdAndIdempotencyKey(storeId, idempotencyKey)
                .orElseGet(() -> createNew(storeId, userId, idempotencyKey, hash, req));

        checkReusable(order, userId, hash);
        return attachRazorpayAndRespond(order);
    }

    // ---------- create ----------

    private OrdersEntity createNew(Long storeId, Long userId, String key, String hash,
                                   OrderCreationRequest req) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return persistence.createPendingOrder(storeId, userId, key, hash, req);
            } catch (DataIntegrityViolationException e) {
                log.error("createPendingOrder failed (attempt {}): {}", attempt,
                        e.getMostSpecificCause().getMessage(), e);
                Optional<OrdersEntity> winner =
                        ordersRepository.findByStoreIdAndIdempotencyKey(storeId, key);
                if (winner.isPresent()) return winner.get();
            }
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Could not place the order. Please try again.");
    }

    // ---------- existing order checks ----------

    private void checkReusable(OrdersEntity order, Long userId, String hash) {
        if (!order.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid request.");
        }
        if (!order.getRequestHash().equals(hash)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Idempotency key reused with a different request.");
        }
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This order is cancelled. Please place a new order.");
        }
    }

    // ---------- razorpay ----------

    private OrderCreationResponse attachRazorpayAndRespond(OrdersEntity order) {
        if (order.getPaymentStatus() == PaymentStatus.PENDING && order.getRazorpayOrderId() == null) {
            String rzpOrderId;
            try {
                rzpOrderId = razorpayService.createOrder(
                        order.getStore().getId(),
                        toPaise(order.getGrandTotal()),
                        order.getCurrency(),
                        order.getOrderNumber());
            } catch (Exception e) {
                log.error("Razorpay failed, order={}", order.getOrderNumber(), e);   // 👈 ADD
                // order PENDING la irukkum, same key la retry panna inga thirumba varum
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Payment gateway unavailable. Please try again.");
            }
            // rendu request ore nerathula vandha, first one mattum win pannum
            persistence.attachRazorpayOrder(order.getId(), rzpOrderId);
            order = ordersRepository.findById(order.getId()).orElseThrow();
        }
        return toResponse(order);
    }

    private OrderCreationResponse toResponse(OrdersEntity o) {
        return new OrderCreationResponse(
                String.valueOf(o.getId()),
                o.getOrderNumber(),
                o.getPaymentStatus().name(),
                o.getRazorpayOrderId(),
                credentialsService.getKeyId(o.getStore().getId()),
                String.valueOf(toPaise(o.getGrandTotal())),   // paise
                o.getCurrency());
    }

    private static long toPaise(BigDecimal rupees) {
        return rupees.setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2)
                .longValueExact();
    }

    // ---------- helpers ----------

    private void validateKey(String key) {
        if (key == null || !key.matches("^[A-Za-z0-9-]{16,64}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Idempotency-Key.");
        }
    }

    /** Items order maariyum same hash varanum, so sort pannitu hash. */
    private String hashOf(OrderCreationRequest req) {
        try {
            List<OrderCreationRequest.Item> sorted = req.items().stream()
                    .sorted(Comparator.comparing(OrderCreationRequest.Item::variantId)
                            .thenComparing(OrderCreationRequest.Item::productId)
                            .thenComparing(OrderCreationRequest.Item::qty))
                    .toList();
            byte[] json = objectMapper.writeValueAsBytes(
                    Arrays.asList(sorted, req.addressId(), req.address()));
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(json));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}