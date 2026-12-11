package com.ordertrack.module3_order;

import com.ordertrack.common.OrderStatus;
import com.ordertrack.common.exception.InvalidOrderStateException;
import com.ordertrack.common.exception.ResourceNotFoundException;
import com.ordertrack.module2_restaurant.MenuItem;
import com.ordertrack.module2_restaurant.MenuItemRepository;
import com.ordertrack.module3_order.dto.PlaceOrderRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * MODULE 3 — Order & Cart Service (Member 3)
 *
 * Owns the OrderStatus state machine. Module 4 (Delivery) calls
 * assignAgent() and advanceStatus() rather than writing to the Order
 * entity directly, so every transition is validated in exactly one
 * place regardless of which module triggered it.
 */
@Service
public class OrderService {

    // CONFIRMED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED, strictly forward, no skipping.
    private static final Map<OrderStatus, OrderStatus> ALLOWED_NEXT = Map.of(
            OrderStatus.CONFIRMED, OrderStatus.PREPARING,
            OrderStatus.PREPARING, OrderStatus.OUT_FOR_DELIVERY,
            OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED
    );

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public Order placeOrder(Long customerId, PlaceOrderRequest request) {
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setRestaurantId(request.getRestaurantId());
        order.setStatus(OrderStatus.CONFIRMED);
        order.setTotalAmount(BigDecimal.ZERO);

        BigDecimal total = BigDecimal.ZERO;
        Order saved = orderRepository.save(order); // save first to get an ID for order_items

        for (PlaceOrderRequest.Item cartItem : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(cartItem.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + cartItem.getMenuItemId()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(saved.getId());
            orderItem.setMenuItemId(menuItem.getId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtOrder(menuItem.getPrice());
            orderItemRepository.save(orderItem);

            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        saved.setTotalAmount(total);
        return orderRepository.save(saved);
    }

    public Order getById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    public List<Order> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    /**
     * Advances status by exactly one step, enforcing the fixed
     * lifecycle. Called by Restaurant (CONFIRMED->PREPARING) and by
     * Delivery Agent / Module 4 (PREPARING->OUT_FOR_DELIVERY->DELIVERED).
     */
    @Transactional
    public Order advanceStatus(Long orderId, OrderStatus requestedStatus) {
        Order order = getById(orderId);
        OrderStatus expected = ALLOWED_NEXT.get(order.getStatus());

        if (expected == null || expected != requestedStatus) {
            throw new InvalidOrderStateException(
                    "Cannot move order " + orderId + " from " + order.getStatus() + " to " + requestedStatus);
        }

        order.setStatus(requestedStatus);
        return orderRepository.save(order);
    }

    // ---- Used by Module 4 (Delivery Assignment) ----

    /**
     * Orders ready to be claimed: the restaurant has marked them
     * PREPARING and no agent has locked them yet. (Freshly placed
     * CONFIRMED orders are not claimable until the restaurant accepts
     * them — see the working-flow document.)
     */
    public List<Order> findClaimableOrders() {
        return orderRepository.findByStatusAndAgentIdIsNull(OrderStatus.PREPARING);
    }

    @Transactional
    public Order assignAgent(Long orderId, Long agentId) {
        Order order = getById(orderId);
        order.setAgentId(agentId);
        return orderRepository.save(order);
    }

    // ---- Absorbed from the old standalone Admin module (Member 3) ----

    public Map<OrderStatus, Long> getOrderCountsByStatus() {
        return orderRepository.findAll().stream()
                .collect(java.util.stream.Collectors.groupingBy(Order::getStatus, java.util.stream.Collectors.counting()));
    }

    public Map<Long, Long> getDeliveredCountByAgent() {
        return orderRepository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED && o.getAgentId() != null)
                .collect(java.util.stream.Collectors.groupingBy(Order::getAgentId, java.util.stream.Collectors.counting()));
    }
}
