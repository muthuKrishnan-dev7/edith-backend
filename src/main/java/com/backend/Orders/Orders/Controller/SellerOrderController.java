package com.backend.Orders.Orders.Controller;


import com.backend.Core.TenantResolve.TenantContext;
import com.backend.Orders.Enums.OrderStatus;
import com.backend.Orders.Enums.WhatsappStatus;
import com.backend.Orders.Orders.DTOs.AdminGetOrderDetails;
import com.backend.Orders.Orders.DTOs.OrderPage;
import com.backend.Orders.Orders.OrdersEntity;
import com.backend.Orders.Orders.OrdersRepo;
import com.backend.Orders.Orders.Services.SellerOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/order")
@RequiredArgsConstructor
public class SellerOrderController {

    private final SellerOrderService sellerOrderService;
    private final OrdersRepo ordersRepo;

    @GetMapping("/getAllorders")
    public OrderPage getOrders(@RequestParam(required = false) Long lastId) {
        return sellerOrderService.getOrders(lastId);
    }

    @GetMapping("/getOrder/{orderId}")
    public AdminGetOrderDetails getOrder(@PathVariable Long orderId) {
        return sellerOrderService.getOrderById(orderId);
    }

    @PatchMapping("/{id}/status")
    public AdminGetOrderDetails.OrderStatus updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return sellerOrderService.updateStatus(id, status);
    }

    @PatchMapping("/{id}/whatsapp-status")
    public AdminGetOrderDetails.OrderStatus updateWhatsappStatus(@PathVariable Long id, @RequestParam WhatsappStatus status) {
        return sellerOrderService.updateWhatsappStatus(id, status);
    }

}
