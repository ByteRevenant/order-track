package com.ordertrack.module1_auth;

import com.ordertrack.common.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * MODULE 1 — Auth & User Management (Member 1)
 *
 * This entity is referenced by every other module (Restaurant.ownerId,
 * Order.customerId / agentId) via plain Long foreign keys rather than
 * JPA relationships, to keep module boundaries loose — Member 1 can
 * change this class without breaking compilation in the other three
 * modules' entities.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
