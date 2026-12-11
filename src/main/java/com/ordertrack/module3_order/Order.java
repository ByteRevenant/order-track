package com.ordertrack.module3_order;

import com.ordertrack.common.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * MODULE 3 — Order & Cart Service (Member 3)
 *
 * agentId starts null and is set by Module 4 (Delivery) once a Redis
 * lock is successfully acquired. Module 3 owns this entity and the
 * status transitions; Module 4 only ever writes agentId and status
 * through OrderService's methods below — never directly — so the
 * transition rules stay enforced in one place.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;

    @Column(name = "agent_id")
    private Long agentId; // null until a delivery agent claims it

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CONFIRMED;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
