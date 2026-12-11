package com.ordertrack.module3_order;

import com.ordertrack.common.OrderStatus;
import com.ordertrack.module3_order.dto.PlaceOrderRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * MODULE 3 — Order & Cart Service (Member 3)
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(Authentication auth, @Valid @RequestBody PlaceOrderRequest request) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(orderService.placeOrder(customerId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getCustomerOrders(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getCustomerOrders(customerId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return ResponseEntity.ok(orderService.advanceStatus(id, status));
    }

    // ---- Absorbed Admin-module analytics endpoints ----

    @GetMapping("/analytics/status-counts")
    public ResponseEntity<Map<OrderStatus, Long>> statusCounts() {
        return ResponseEntity.ok(orderService.getOrderCountsByStatus());
    }

    @GetMapping("/analytics/agent-performance")
    public ResponseEntity<Map<Long, Long>> agentPerformance() {
        return ResponseEntity.ok(orderService.getDeliveredCountByAgent());
    }
}
