package com.ordertrack.module2_restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByApprovedTrue();
    List<Restaurant> findByApprovedFalse();
    List<Restaurant> findByOwnerId(Long ownerId);
    List<Restaurant> findByNameContainingIgnoreCaseAndApprovedTrue(String name);
}
