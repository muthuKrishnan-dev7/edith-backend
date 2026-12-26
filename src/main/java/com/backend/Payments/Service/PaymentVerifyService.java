package com.backend.Payments.Service;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Orders.Enums.PaymentStatus;
import com.backend.Payments.DTOs.PaymentSuccessResponse;
import com.backend.Payments.DTOs.VerifyPaymentRequest;
import com.backend.Payments.PaymentEntity;
import com.backend.Payments.PaymentRepo;
import com.backend.Payments.PaymentService;
import com.backend.Razorpay.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PaymentVerifyService {

    private final PaymentRepo paymentRepository;
    private final RazorpayService razorpayService;
    private final PaymentService paymentService;
    private final PaymentResponseBuilder responseBuilder;

    // @Transactional vendaam: Razorpay API call DB transaction kulla irukka koodathu
    public PaymentSuccessResponse verifyAndMarkPaid(VerifyPaymentRequest req) {
        Long storeId = TenantContext.requireTenantId();
        Long userId = (Long) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        // 1) intha order intha store, intha user ku sondhama
        PaymentEntity p = paymentRepository
                .findByStoreIdAndRazorpayOrderId(storeId, req.razorpayOrderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        if (!p.getOrder().getUser().getId().equals(userId))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found.");

        // 2) already paid na response mattum thirumba kudu (refresh / double call)
        if (p.getStatus() == PaymentStatus.PAID)
            return responseBuilder.build(storeId, req.razorpayOrderId());

        // 3) signature check
        if (!razorpayService.verifyPaymentSignature(storeId,
                req.razorpayOrderId(), req.razorpayPaymentId(), req.razorpaySignature()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid payment signature.");

        // 4) amount + order id Razorpay kitta irundhu, client kitta illa
        RazorpayService.PaymentInfo info =
                razorpayService.fetchPayment(storeId, req.razorpayPaymentId());

        if (!req.razorpayOrderId().equals(info.orderId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment does not match order.");

        if (info.amountPaise() != PaymentService.toPaise(p))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment amount mismatch.");

        // 5) mark paid (thani transaction), apram response build (thani read transaction)
        paymentService.markPaid(storeId, req.razorpayOrderId(),
                req.razorpayPaymentId(), info.amountPaise(), info.method());

        return responseBuilder.build(storeId, req.razorpayOrderId());
    }
}