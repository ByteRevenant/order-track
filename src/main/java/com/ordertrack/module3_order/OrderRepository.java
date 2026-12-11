package com.ordertrack.module3_order;

import com.ordertrack.common.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

    List<Order> findByAgentId(Long agentId);

    // Used by Module 4 to show agents what's available to claim.
    // agentId IS NULL is important — an order with status CONFIRMED
    // but already locked by an agent should not show up again.
    List<Order> findByStatusAndAgentIdIsNull(OrderStatus status);
}
