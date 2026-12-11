package com.ordertrack.module4_delivery;

import com.ordertrack.common.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * MODULE 4 — Delivery Assignment & Real-Time Tracking (Member 4)
 *
 * LITE VERSION: just logs status changes instead of publishing to Redis.
 * The order status itself is always saved in the database.
 */
@Service
public class OrderStatusPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderStatusPublisher.class);

    public void publishStatusChange(Long orderId, OrderStatus newStatus) {
        log.info("Order {} status changed to {}", orderId, newStatus);
    }
}
