package com.backend.Orders.Orders.Services;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Orders.Enums.OrderStatus;
import com.backend.Orders.Enums.WhatsappStatus;
import com.backend.Orders.OrderItems.OrderItemsEntity;
import com.backend.Orders.OrderItems.OrderItemsRepo;
import com.backend.Orders.Orders.DTOs.AdminGetOrderDetails;
import com.backend.Orders.Orders.DTOs.OrderPage;
import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Orders.Orders.OrdersRepo;
import com.backend.Payments.PaymentEntity;
import com.backend.Payments.PaymentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SellerOrderService {

    private final OrdersRepo ordersRepo;
    private final OrderItemsRepo orderItemsRepo;
    private final PaymentRepo paymentRepo;

    @Transactional(readOnly = true)
    public OrderPage getOrders(Long lastId) {
        long storeId = TenantContext.requireTenantId();

        List<OrdersEntity> rows = lastId == null
                ? ordersRepo.findTop21ByStoreIdOrderByIdDesc(storeId)
                : ordersRepo.findTop21ByStoreIdAndIdLessThanOrderByIdDesc(storeId, lastId);

        boolean hasMore = rows.size() > 20;
        List<OrdersEntity> orders = rows.stream().limit(20).toList();
        List<Long> ids = orders.stream().map(OrdersEntity::getId).toList();

        Map<Long, List<OrderItemsEntity>> items = orderItemsRepo
                .findByStoreIdAndOrderIdIn(storeId, ids)
                .stream()
                .collect(Collectors.groupingBy(i -> i.getOrder().getId()));

        List<String> rzpIds = orders.stream()
                .map(OrdersEntity::getRazorpayOrderId)
                .filter(Objects::nonNull)
                .toList();

        Map<String, String> paymentIds = paymentRepo.findByRazorpayOrderIdIn(rzpIds)
                .stream()
                .filter(p -> p.getRazorpayPaymentId() != null)
                .collect(Collectors.toMap(
                        PaymentEntity::getRazorpayOrderId,
                        PaymentEntity::getRazorpayPaymentId,
                        (a, b) -> b));

        List<AdminGetOrderDetails> result = orders.stream()
                .map(o -> toDto(o,
                        items.getOrDefault(o.getId(), List.of()),
                        paymentIds.get(o.getRazorpayOrderId())))
                .toList();

        return new OrderPage(result, hasMore);
    }

    @Transactional(readOnly = true)
    public AdminGetOrderDetails getOrderById(Long orderId) {
        long storeId = TenantContext.requireTenantId();
        OrdersEntity o = findOrder(orderId);

        String paymentId = o.getRazorpayOrderId() == null ? null : paymentRepo
                .findByRazorpayOrderIdIn(List.of(o.getRazorpayOrderId()))
                .stream()
                .map(PaymentEntity::getRazorpayPaymentId)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);

        return toDto(o, orderItemsRepo.findByStoreIdAndOrderIdIn(storeId, List.of(orderId)), paymentId);
    }

    private OrdersEntity findOrder(Long id) {
        return ordersRepo.findByIdAndStoreId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private AdminGetOrderDetails.OrderStatus toStatus(OrdersEntity o) {
        return new AdminGetOrderDetails.OrderStatus(
                o.getWhatsappStatus() == null ? WhatsappStatus.NOT_SENT.name() : o.getWhatsappStatus().name(),
                o.getCustomerNote(),
                o.getOrderStatus().getDisplayName(),
                o.getOrderStatus().allowedNext().stream().map(Enum::name).toList());
    }

    private AdminGetOrderDetails toDto(OrdersEntity o, List<OrderItemsEntity> list, String paymentId) {
        return new AdminGetOrderDetails(
                o.getId(),
                o.getOrderNumber(),
                o.getUser().getId(),
                o.getRecipientName(),
                toStatus(o),
                new AdminGetOrderDetails.OrderPayment(
                        paymentId,
                        o.getPaymentMethod() == null ? null : o.getPaymentMethod().toString(),
                        o.getPaymentStatus().getDisplayName(),
                        o.getSubTotal(), o.getDiscountTotal(), o.getShippingAmount(),
                        o.getTaxAmount(), o.getGrandTotal()),
                o.getCreatedAt(),
                list.stream().map(i -> new AdminGetOrderDetails.OrderedItem(
                        i.getId(), i.getProductName(), i.getProductSize(), i.getProductColor(),
                        i.getImageUrl(), i.getQuantity(), i.getUnitPrice(),
                        i.getUnitPrice()
                                .subtract(i.getDiscountAmount())
                                .multiply(BigDecimal.valueOf(i.getQuantity())),
                        i.getSku())).toList(),
                new AdminGetOrderDetails.OrderAddress(
                        o.getAddressLabel().name(), o.getPhone(), o.getAlternatePhone(), o.getEmail(),
                        o.getAddressLine1(), o.getAddressLine2(), o.getCity(),
                        o.getDistrict(), o.getPincode(), o.getState(), o.getCountry())
        );
    }


    @Transactional
    public AdminGetOrderDetails.OrderStatus updateStatus(Long id, OrderStatus next) {
        OrdersEntity o = findOrder(id);
        if (!o.getOrderStatus().canMoveTo(next))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid status change");

        o.setOrderStatus(next);
        o.setWhatsappStatus(WhatsappStatus.NOT_SENT); // pudhu status, message innum pogala
        return toStatus(o);
    }

    @Transactional
    public AdminGetOrderDetails.OrderStatus updateWhatsappStatus(Long id, WhatsappStatus status) {
        OrdersEntity o = findOrder(id);
        o.setWhatsappStatus(status);
        return toStatus(o);
    }
}