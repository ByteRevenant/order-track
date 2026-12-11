package com.ordertrack.module4_delivery;

import com.ordertrack.module3_order.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MODULE 4 — Delivery Assignment & Real-Time Tracking (Member 4 / Tanmaya)
 * Role restriction (AGENT) is enforced centrally in SecurityConfig.
 */
@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/available-orders")
    public ResponseEntity<List<Order>> availableOrders() {
        return ResponseEntity.ok(deliveryService.getAvailableOrders());
    }

    @PostMapping("/claim/{orderId}")
    public ResponseEntity<Order> claim(Authentication auth, @PathVariable Long orderId) {
        Long agentId = (Long) auth.getPrincipal();
        // If two agents hit this endpoint for the same orderId at the
        // same time, exactly one of these calls returns 200 — the
        // other gets a 409 CONFLICT via OrderAlreadyAssignedException
        // (see GlobalExceptionHandler). This is the behavior the
        // concurrency test in src/test verifies directly.
        return ResponseEntity.ok(deliveryService.claimOrder(orderId, agentId));
    }

    @PatchMapping("/{orderId}/delivered")
    public ResponseEntity<Order> markDelivered(@PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryService.markDelivered(orderId));
    }
}
