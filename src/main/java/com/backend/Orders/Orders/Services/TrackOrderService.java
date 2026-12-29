package com.backend.Orders.Orders.Services;

import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Orders.DTOs.CustomerOrder.GetOrder;
import com.backend.Orders.OrderItems.OrderItemsEntity;
import com.backend.Orders.OrderItems.OrderItemsRepo;
import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Orders.Orders.OrdersRepo;
import com.backend.Store.StoreProfile.StoreProfileEntity;
import com.backend.Store.StoreProfile.StoreProfileRepo;
import com.backend.Users.User.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrackOrderService {

    private final OrdersRepo ordersRepo;
    private final OrderItemsRepo orderItemsRepo;
    private final StoreProfileRepo storeProfileRepo;

    public List<GetOrder.Summary> getOrders() {
        var orders = ordersRepo.findByStore_IdAndUser_IdOrderByCreatedAtDesc(
                TenantContext.requireTenantId(), currentUserId());

        var items = orderItemsRepo
                .findByOrder_IdInOrderById(orders.stream().map(OrdersEntity::getId).toList())
                .stream().collect(Collectors.groupingBy(i -> i.getOrder().getId()));

        return orders.stream().map(o -> {
            var list = items.getOrDefault(o.getId(), List.of());
            return new GetOrder.Summary(o.getId(), o.getOrderNumber(), o.getOrderStatus().name(),
                    o.getCreatedAt(), o.getGrandTotal(), o.getCurrency(), list.size(),
                    list.isEmpty() ? null : toItem(list.get(0)));
        }).toList();
    }

    public GetOrder getOrderById(Long orderId) {
        var o = ordersRepo.findByIdAndStore_IdAndUser_Id(
                        orderId, TenantContext.requireTenantId(), currentUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        var items = orderItemsRepo.findByOrder_IdInOrderById(List.of(o.getId()))
                .stream().map(this::toItem).toList();

        var address = new GetOrder.Address(o.getRecipientName(), o.getPhone(), o.getAddressLine1(),
                o.getAddressLine2(), o.getCity(), o.getDistrict(), o.getState(),
                o.getPincode(), o.getCountry());

        String whatsapp = storeProfileRepo.findByStoreId(o.getStore().getId())
                .map(StoreProfileEntity::getWhatsappNumber)
                .orElse(null);

        return new GetOrder(o.getId(), o.getOrderNumber(), o.getOrderStatus().name(),
                o.getPaymentStatus().name(), o.getPaymentMethod().name(), o.getCreatedAt(),
                o.getCurrency(), o.getSubTotal(), o.getDiscountTotal(), o.getTaxAmount(),
                o.getShippingAmount(), o.getPlatformFee(), o.getGrandTotal(), o.getTrackingNumber(),
                o.getCourierName(), o.getEstimatedDeliveryDate(),
                whatsapp, items, address);
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("Please login.");
        }

        // a seller and a customer can have the same id number, so check the role
        boolean customer = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));
        if (!customer) {
            throw new AccessDeniedException("Customers only.");
        }

        return Long.valueOf(String.valueOf(auth.getPrincipal()));
    }

    private GetOrder.Item toItem(OrderItemsEntity i) {
        return new GetOrder.Item(
                i.getProduct() == null ? null : i.getProduct().getId(),
                i.getProductVariant() == null ? null : i.getProductVariant().getId(),
                i.getProductName(), i.getProductColor(), i.getProductSize(), i.getImageUrl(),
                i.getUnitPrice(), i.getDiscountAmount(), i.getQuantity(), i.getLineTotal());
    }
}