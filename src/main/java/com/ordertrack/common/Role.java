package com.ordertrack.common;

/**
 * Shared across all four modules — do not redefine this in your own
 * module. If you need a role-specific permission, add it in your
 * module's own code, not here.
 */
public enum Role {
    CUSTOMER,
    RESTAURANT,
    AGENT,
    ADMIN
}
