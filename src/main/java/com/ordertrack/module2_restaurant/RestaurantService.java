package com.ordertrack.module2_restaurant;

import com.ordertrack.common.exception.ResourceNotFoundException;
import com.ordertrack.module2_restaurant.dto.CreateMenuItemRequest;
import com.ordertrack.module2_restaurant.dto.CreateRestaurantRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * MODULE 2 — Restaurant & Menu Service (Member 2)
 */
@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public Restaurant createRestaurant(Long ownerId, CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setOwnerId(ownerId);
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setApproved(false); // must go through Admin approval first
        return restaurantRepository.save(restaurant);
    }

    public List<Restaurant> browsePublic(String search) {
        if (search == null || search.isBlank()) {
            return restaurantRepository.findByApprovedTrue();
        }
        return restaurantRepository.findByNameContainingIgnoreCaseAndApprovedTrue(search);
    }

    public MenuItem addMenuItem(Long restaurantId, Long requesterId, CreateMenuItemRequest request) {
        Restaurant restaurant = getOwnedRestaurant(restaurantId, requesterId);

        MenuItem item = new MenuItem();
        item.setRestaurantId(restaurant.getId());
        item.setName(request.getName());
        item.setPrice(request.getPrice());
        return menuItemRepository.save(item);
    }

    public List<MenuItem> getMenu(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    private Restaurant getOwnedRestaurant(Long restaurantId, Long requesterId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + restaurantId));
        if (!restaurant.getOwnerId().equals(requesterId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You do not own this restaurant");
        }
        return restaurant;
    }

    // ---- Absorbed from the old standalone Admin module (Member 2) ----

    public List<Restaurant> getPendingApprovals() {
        return restaurantRepository.findByApprovedFalse();
    }

    public Restaurant approve(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + restaurantId));
        restaurant.setApproved(true);
        return restaurantRepository.save(restaurant);
    }
}
