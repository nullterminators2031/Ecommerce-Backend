package com.ecommerce.api.service;

import com.ecommerce.api.dto.OrderDto;
import com.ecommerce.api.dto.OrderRequest;
import com.ecommerce.api.exception.BadRequestException;
import com.ecommerce.api.exception.ResourceNotFoundException;
import com.ecommerce.api.model.*;
import com.ecommerce.api.repository.OrderRepository;
import com.ecommerce.api.repository.ProductRepository;
import com.ecommerce.api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartService cartService;

    public List<OrderDto> getOrdersForUser(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return orders.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public OrderDto placeOrder(Long userId, OrderRequest orderRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Order order;

        if (orderRequest != null && orderRequest.getProductId() != null) {
            // Direct purchase
            Product product = productRepository.findById(orderRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            int quantity = orderRequest.getQuantity() != null ? orderRequest.getQuantity() : 1;
            if (product.getStockQuantity() < quantity) {
                throw new BadRequestException("Not enough stock available");
            }

            // Decrement stock
            product.setStockQuantity(product.getStockQuantity() - quantity);
            productRepository.save(product);

            BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity));

            order = Order.builder()
                    .user(user)
                    .totalAmount(totalAmount)
                    .status("PENDING")
                    .items(new ArrayList<>())
                    .build();

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(quantity)
                    .price(product.getPrice())
                    .build();

            order.getItems().add(orderItem);
            order = orderRepository.save(order);

        } else {
            // Checkout Cart
            Cart cart = cartService.getOrCreateCart(userId);
            if (cart.getItems().isEmpty()) {
                throw new BadRequestException("Cart is empty");
            }

            // Validate stock
            for (CartItem item : cart.getItems()) {
                if (item.getProduct().getStockQuantity() < item.getQuantity()) {
                    throw new BadRequestException("Not enough stock for product: " + item.getProduct().getName());
                }
            }

            BigDecimal totalAmount = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();

            order = Order.builder()
                    .user(user)
                    .status("PENDING")
                    .items(new ArrayList<>())
                    .build();

            for (CartItem item : cart.getItems()) {
                Product product = item.getProduct();
                // Decrement stock
                product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
                productRepository.save(product);

                BigDecimal itemSubtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                totalAmount = totalAmount.add(itemSubtotal);

                orderItems.add(OrderItem.builder()
                        .order(order)
                        .product(product)
                        .quantity(item.getQuantity())
                        .price(product.getPrice())
                        .build());
            }

            order.setTotalAmount(totalAmount);
            order.getItems().addAll(orderItems);
            order = orderRepository.save(order);

            // Clear Cart
            cartService.clearCart(cart);
        }

        return mapToDto(order);
    }

    private OrderDto mapToDto(Order order) {
        List<OrderDto.OrderItemDto> itemDtos = order.getItems().stream()
                .map(item -> OrderDto.OrderItemDto.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .productImageUrl(item.getProduct().getImageUrl())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDto.builder()
                .id(order.getId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(itemDtos)
                .build();
    }
}
