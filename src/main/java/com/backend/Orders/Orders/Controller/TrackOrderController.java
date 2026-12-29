package com.backend.Orders.Orders.Controller;

import com.backend.Orders.DTOs.CustomerOrder.GetOrder;
import com.backend.Orders.Orders.Services.TrackOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/orders")
@RequiredArgsConstructor
public class TrackOrderController {

    private final TrackOrderService trackOrderService;

    @GetMapping("/getOrders")
    public ResponseEntity<List<GetOrder.Summary>> getOrders() {
        return ResponseEntity.ok(trackOrderService.getOrders());
    }

    @GetMapping("/getOrderById/{orderId}")
    public ResponseEntity<GetOrder> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(trackOrderService.getOrderById(orderId));
    }

}
