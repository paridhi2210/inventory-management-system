
package com.inventory.inventory_management.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.inventory.inventory_management.dto.OrderItemRequest;
import com.inventory.inventory_management.dto.OrderItemResponse;
import com.inventory.inventory_management.dto.OrderRequest;
import com.inventory.inventory_management.dto.OrderResponse;

import com.inventory.inventory_management.entity.Order;
import com.inventory.inventory_management.entity.OrderItem;
import com.inventory.inventory_management.entity.OrderStatus;
import com.inventory.inventory_management.entity.Product;

import com.inventory.inventory_management.repository.OrderRepository;
import com.inventory.inventory_management.repository.ProductRepository;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // Convert Order entity into Response DTO
    private OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                items
        );
    }

    // Create an order
    public OrderResponse createOrder(OrderRequest request) {

        List<OrderItemRequest> requestedItems = request.getItems();

        // Prevent duplicate product entries
        Set<Long> productIds = new HashSet<>();

        for (OrderItemRequest item : requestedItems) {
            if (!productIds.add(item.getProductId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A product cannot appear twice in the same order"
                );
            }
        }

        // Lock products in ID order to reduce deadlock risk
        List<Long> sortedIds = requestedItems.stream()
                .map(OrderItemRequest::getProductId)
                .sorted()
                .toList();

        Map<Long, Product> lockedProducts = new HashMap<>();

        for (Long productId : sortedIds) {

            Product product = productRepository
                    .findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + productId
                    ));

            lockedProducts.put(productId, product);
        }

        Order order = new Order();

        order.setCustomerName(request.getCustomerName().trim());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PLACED);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Create order items and reduce available stock
        for (OrderItemRequest itemRequest : requestedItems) {

            Product product = lockedProducts.get(
                    itemRequest.getProductId()
            );

            Integer requestedQuantity = itemRequest.getQuantity();

            if (product.getQuantity() < requestedQuantity) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for product: "
                                + product.getName()
                );
            }

            BigDecimal unitPrice = product.getPrice();

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(requestedQuantity)
            );

            totalAmount = totalAmount.add(subtotal);

            // Reduce product stock
            product.setQuantity(
                    product.getQuantity() - requestedQuantity
            );

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setQuantity(requestedQuantity);
            orderItem.setUnitPrice(unitPrice);
            orderItem.setSubtotal(subtotal);

            order.addItem(orderItem);
        }

        order.setTotalAmount(totalAmount);

        // Cascade saves all order items
        Order savedOrder = orderRepository.save(order);

        return toResponse(savedOrder);
    }

    // Get all orders
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get order by ID
    @Transactional(readOnly = true)
    public Optional<OrderResponse> getOrderById(Long id) {

        return orderRepository.findById(id)
                .map(this::toResponse);
    }

    // Cancel an order and restore stock
    public Optional<OrderResponse> cancelOrder(Long id) {

        Optional<Order> optionalOrder =
                orderRepository.findByIdForUpdate(id);

        if (optionalOrder.isEmpty()) {
            return Optional.empty();
        }

        Order order = optionalOrder.get();

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order has already been cancelled"
            );
        }

        // Lock products in ID order
        List<Long> productIds = order.getItems()
                .stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .sorted()
                .toList();

        Map<Long, Product> lockedProducts = new HashMap<>();

        for (Long productId : productIds) {

            Product product = productRepository
                    .findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + productId
                    ));

            lockedProducts.put(productId, product);
        }

        // Restore stock for every order item
        for (OrderItem item : order.getItems()) {

            Product product = lockedProducts.get(
                    item.getProduct().getId()
            );

            product.setQuantity(
                    product.getQuantity() + item.getQuantity()
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        Order updatedOrder = orderRepository.save(order);

        return Optional.of(toResponse(updatedOrder));
    }
}
