package com.ordertrack.module4_delivery;

import com.ordertrack.common.OrderStatus;
import com.ordertrack.common.exception.OrderAlreadyAssignedException;
import com.ordertrack.module3_order.Order;
import com.ordertrack.module3_order.OrderService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * MODULE 4 — Delivery Assignment & Real-Time Tracking (Member 4 / Tanmaya)
 *
 * This is where the concurrency guarantee actually happens. Read
 * claimOrder() alongside LockService's class comment — together
 * they're the core deliverable of this project and the part worth
 * explaining in the most depth in your report and viva.
 */
@Service
public class DeliveryService {

    // How long an agent has to update the order's status before the
    // lock auto-releases and the order becomes claimable again.
    // 30 minutes is generous for a demo; tune based on real testing.
    private static final Duration LOCK_TTL = Duration.ofMinutes(30);

    private final LockService lockService;
    private final OrderStatusPublisher publisher;
    private final OrderService orderService;

    public DeliveryService(LockService lockService, OrderStatusPublisher publisher, OrderService orderService) {
        this.lockService = lockService;
        this.publisher = publisher;
        this.orderService = orderService;
    }

    public List<Order> getAvailableOrders() {
        return orderService.findClaimableOrders();
    }

    /**
     * The core method. Multiple agents may call this for the SAME
     * orderId at the same instant — Redis's atomic SETNX (via
     * LockService#tryLock) is what guarantees only one of those
     * concurrent calls proceeds past the `if` below.
     */
    public Order claimOrder(Long orderId, Long agentId) {
        boolean acquired = lockService.tryLock(orderId, agentId, LOCK_TTL);

        if (!acquired) {
            // Another agent's request won the race. This is not an
            // error in the system — it's the system working correctly.
            throw new OrderAlreadyAssignedException(
                    "Order " + orderId + " was already claimed by another agent");
        }

        // Only the winning request reaches this line.
        orderService.assignAgent(orderId, agentId);
        Order updated = orderService.advanceStatus(orderId, OrderStatus.OUT_FOR_DELIVERY);

        publisher.publishStatusChange(orderId, OrderStatus.OUT_FOR_DELIVERY);
        return updated;
    }

    public Order markDelivered(Long orderId) {
        Order updated = orderService.advanceStatus(orderId, OrderStatus.DELIVERED);
        lockService.release(orderId); // clean up — don't wait for TTL expiry
        publisher.publishStatusChange(orderId, OrderStatus.DELIVERED);
        return updated;
    }
}
