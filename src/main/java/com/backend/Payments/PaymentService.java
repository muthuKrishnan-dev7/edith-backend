package com.backend.Payments;

import com.backend.Orders.Enums.OrderStatus;
import com.backend.Orders.Enums.PaymentMethod;
import com.backend.Orders.Enums.PaymentStatus;
import com.backend.Orders.Orders.OrdersEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepo paymentRepository;

    @Transactional
    public void markPaid(Long storeId, String rzpOrderId, String rzpPaymentId,
                         long paidPaise, String rzpMethod) {

        PaymentEntity p = paymentRepository.findForUpdate(storeId, rzpOrderId).orElse(null);
        if (p == null) return;                                    // theriyaadha order

        if (p.getStatus() == PaymentStatus.PAID) return;          // already done, idempotent

        long expected = toPaise(p);
        if (expected != paidPaise) {
            log.warn("Amount mismatch payment={} expected={} got={}", p.getId(), expected, paidPaise);
            return;                                               // PAID nu mathaadhinga
        }

        p.setStatus(PaymentStatus.PAID);
        p.setRazorpayPaymentId(rzpPaymentId);
        p.setMethod(mapMethod(rzpMethod));
        p.setFailureReason(null);

        OrdersEntity o = p.getOrder();
        if (o.getOrderStatus() == OrderStatus.CANCELLED) {
            // expire aagi cancel aana apram panam vandhuchu -> manual review / refund venum
            log.error("Paid after cancel order={} payment={}", o.getId(), p.getId());
            return;
        }
        o.setPaymentStatus(PaymentStatus.PAID);
//        o.setOrderStatus(OrderStatus.CONFIRMED);                  // unga enum value
        o.setPaymentMethod(p.getMethod() != null ? p.getMethod() : o.getPaymentMethod());
    }

    @Transactional
    public void markFailed(Long storeId, String rzpOrderId, String reason) {
        paymentRepository.findForUpdate(storeId, rzpOrderId).ifPresent(p -> {
            if (p.getStatus() == PaymentStatus.PAID) return;      // success ku apram failed vandhaalum ignore
            p.setStatus(PaymentStatus.FAILED);
            p.setFailureReason(reason);
        });
    }

    public static long toPaise(PaymentEntity p) {
        return p.getAmount().setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    private PaymentMethod mapMethod(String m) {
        if (m == null) return null;
        try {
            return PaymentMethod.valueOf(m.toUpperCase());        // upi, card, netbanking, wallet
        } catch (IllegalArgumentException e) {
            return null;                                          // enum ku match aagala na null
        }
    }

    @Transactional
    public void cancelPayment(String razorpayOrderId) {
        PaymentEntity p = paymentRepository.findByRazorpayOrderId(razorpayOrderId).orElseThrow();
        if (p.getStatus() == PaymentStatus.PENDING) {
            p.setStatus(PaymentStatus.CANCELLED);
            p.setFailureReason("Cancelled by user");
        }
    }

    @Transactional
    public void failPayment(String razorpayOrderId, String reason) {
        PaymentEntity p = paymentRepository.findByRazorpayOrderId(razorpayOrderId).orElseThrow();
        if (p.getStatus() == PaymentStatus.PENDING || p.getStatus() == PaymentStatus.CANCELLED) {
            p.setStatus(PaymentStatus.FAILED);
            p.setFailureReason(reason);
        }
    }

}