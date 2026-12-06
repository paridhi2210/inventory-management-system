
package com.inventory.inventory_management.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.inventory.inventory_management.entity.OrderStatus;

public class OrderResponse {

    private Long id;
    private String customerName;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private List<OrderItemResponse> items;

    public OrderResponse(
            Long id,
            String customerName,
            LocalDateTime orderDate,
            OrderStatus status,
            BigDecimal totalAmount,
            List<OrderItemResponse> items) {

        this.id = id;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }
}
