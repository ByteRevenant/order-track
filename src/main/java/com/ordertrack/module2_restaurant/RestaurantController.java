package com.ordertrack.module2_restaurant;

import com.ordertrack.module2_restaurant.dto.CreateMenuItemRequest;
import com.ordertrack.module2_restaurant.dto.CreateRestaurantRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MODULE 2 — Restaurant & Menu Service (Member 2)
 *
 * GET endpoints are public (see SecurityConfig). Write endpoints
 * require RESTAURANT role; the approve endpoint requires ADMIN —
 * this is the "Admin login/permissions" piece absorbed from Module 1
 * in terms of auth, but the approval logic itself lives here since
 * it's restaurant-entity management.
 */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<Restaurant> create(Authentication auth, @Valid @RequestBody CreateRestaurantRequest request) {
        Long ownerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(restaurantService.createRestaurant(ownerId, request));
    }

    @GetMapping
    public ResponseEntity<List<Restaurant>> browse(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(restaurantService.browsePublic(search));
    }

    @PostMapping("/{restaurantId}/menu")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<MenuItem> addMenuItem(
            Authentication auth,
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateMenuItemRequest request
    ) {
        Long requesterId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(restaurantService.addMenuItem(restaurantId, requesterId, request));
    }

    @GetMapping("/{restaurantId}/menu")
    public ResponseEntity<List<MenuItem>> getMenu(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(restaurantService.getMenu(restaurantId));
    }

    // ---- Absorbed Admin-module endpoints ----

    @GetMapping("/pending-approval")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Restaurant>> pendingApprovals() {
        return ResponseEntity.ok(restaurantService.getPendingApprovals());
    }

    @PatchMapping("/{restaurantId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Restaurant> approve(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(restaurantService.approve(restaurantId));
    }
}
