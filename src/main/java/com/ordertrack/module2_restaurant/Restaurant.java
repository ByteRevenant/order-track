package com.ordertrack.module2_restaurant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODULE 2 — Restaurant & Menu Service (Member 2)
 *
 * ownerId is a plain Long referencing module1_auth.User.id — not a
 * JPA @ManyToOne — to keep Module 2 compilable without a hard
 * dependency on Module 1's entity internals.
 */
@Entity
@Table(name = "restaurants")
@Getter
@Setter
@NoArgsConstructor
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private String name;

    private String address;

    @Column(name = "cuisine_type")
    private String cuisineType;

    // Absorbed-Admin-module responsibility (Member 2): new restaurants
    // start unapproved and only appear in public browse once an Admin
    // approves them. See RestaurantController#approve.
    @Column(nullable = false)
    private boolean approved = false;
}
