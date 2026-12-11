package com.ordertrack.common.exception;

/**
 * Thrown when an agent attempts to claim an order that another agent
 * has already locked. This is not a bug — under real concurrent load,
 * this exception firing for the "losing" agent is the system working
 * correctly. See module4_delivery.DeliveryService.
 */
public class OrderAlreadyAssignedException extends RuntimeException {
    public OrderAlreadyAssignedException(String message) {
        super(message);
    }
}
