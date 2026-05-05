package com.example.flipkartclone.service;

import com.example.flipkartclone.dto.OrderDTO;
import com.example.flipkartclone.dto.OrderItemDTO;
import com.example.flipkartclone.entity.*;
import com.example.flipkartclone.exception.BadRequestException;
import com.example.flipkartclone.exception.ResourceNotFoundException;
import com.example.flipkartclone.repository.CartRepository;
import com.example.flipkartclone.repository.OrderItemRepository;
import com.example.flipkartclone.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private AuthService authService;

    @Transactional
    public OrderDTO placeOrder(Long userId, OrderDTO orderDTO) {
        logger.info("Placing order for user: {}", userId);

        User user = authService.getUserById(userId);

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // Create order
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .totalAmount(cart.getTotalPrice())
                .status(Order.OrderStatus.PENDING)
                .shippingAddress(orderDTO.getShippingAddress() != null ? orderDTO.getShippingAddress() : user.getAddress())
                .city(orderDTO.getCity() != null ? orderDTO.getCity() : user.getCity())
                .state(orderDTO.getState() != null ? orderDTO.getState() : user.getState())
                .zipCode(orderDTO.getZipCode() != null ? orderDTO.getZipCode() : user.getZipCode())
                .build();

        // Add order items
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getProduct().getFinalPrice())
                    .build();
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        order = orderRepository.save(order);

        // Clear cart
        cart.getItems().clear();
        cartRepository.save(cart);

        logger.info("Order placed successfully with order number: {}", order.getOrderNumber());
        return convertToDTO(order);
    }

    public OrderDTO getOrderById(Long orderId) {
        logger.info("Fetching order with id: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        return convertToDTO(order);
    }

    public OrderDTO getOrderByOrderNumber(String orderNumber) {
        logger.info("Fetching order with order number: {}", orderNumber);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with order number: " + orderNumber));

        return convertToDTO(order);
    }

    public Page<OrderDTO> getUserOrders(Long userId, Pageable pageable) {
        logger.info("Fetching orders for user: {}", userId);

        Page<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return orders.map(this::convertToDTO);
    }

    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        logger.info("Fetching all orders");

        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(this::convertToDTO);
    }

    public OrderDTO updateOrderStatus(Long orderId, String status) {
        logger.info("Updating order {} status to: {}", orderId, status);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        try {
            order.setStatus(Order.OrderStatus.valueOf(status.toUpperCase()));

            if (status.equalsIgnoreCase("DELIVERED")) {
                order.setDeliveryDate(LocalDateTime.now());
            }

            order = orderRepository.save(order);
            logger.info("Order status updated successfully");
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid order status: " + status);
        }

        return convertToDTO(order);
    }

    public void cancelOrder(Long orderId) {
        logger.info("Cancelling order with id: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == Order.OrderStatus.DELIVERED ||
            order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot cancel order with status: " + order.getStatus());
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        logger.info("Order cancelled successfully");
    }

    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private OrderDTO convertToDTO(Order order) {
        List<OrderItemDTO> items = order.getItems().stream()
                .map(item -> OrderItemDTO.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .productImage(item.getProduct().getImageUrl())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().toString())
                .shippingAddress(order.getShippingAddress())
                .city(order.getCity())
                .state(order.getState())
                .zipCode(order.getZipCode())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(items)
                .deliveryDate(order.getDeliveryDate())
                .build();
    }
}

