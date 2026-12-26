package com.backend.Payments.Service;

import com.backend.Orders.OrderItems.OrderItemsRepo;
import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Payments.DTOs.PaymentSuccessResponse;
import com.backend.Payments.PaymentEntity;
import com.backend.Payments.PaymentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PaymentResponseBuilder {

    private final PaymentRepo paymentRepository;
    private final OrderItemsRepo orderItemsRepository;

    @Transactional(readOnly = true)
    public PaymentSuccessResponse build(Long storeId, String rzpOrderId) {
        PaymentEntity p = paymentRepository
                .findByStoreIdAndRazorpayOrderId(storeId, rzpOrderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        OrdersEntity o = p.getOrder();

        List<PaymentSuccessResponse.Item> items = orderItemsRepository.findByOrderId(o.getId())
                .stream()
                .map(i -> new PaymentSuccessResponse.Item(
                        i.getProductName(),
                        i.getProductColor(),
                        i.getProductSize(),
                        i.getQuantity(),
                        i.getLineTotal().toPlainString()))
                .toList();

        String address = Stream.of(o.getAddressLine1(), o.getAddressLine2(), o.getCity(),
                        o.getDistrict(), o.getState(), o.getPincode())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(", "));

        return new PaymentSuccessResponse(
                String.valueOf(o.getId()),
                o.getOrderNumber(),
                o.getPaymentStatus().name(),
                o.getPaymentMethod() == null ? null : o.getPaymentMethod().name(),
                p.getRazorpayPaymentId(),
                o.getGrandTotal().toPlainString(),
                o.getCurrency(),
                o.getRecipientName(),
                address,
                items);
    }
}