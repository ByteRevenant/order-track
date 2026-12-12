package com.ordertrack.common;

/**
 * The order lifecycle. Owned conceptually by Member 3 (Order & Cart
 * Service) but lives here in `common` because Member 4 (Delivery)
 * also reads and writes it. Do not add a transition here without
 * updating OrderService's transition-validation logic.
 */
//first contribution to collaborative project
public enum OrderStatus {
    CONFIRMED,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED
}
