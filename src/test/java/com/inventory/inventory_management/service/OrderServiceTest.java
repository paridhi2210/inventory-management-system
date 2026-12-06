
package com.inventory.inventory_management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.inventory.inventory_management.dto.OrderItemRequest;
import com.inventory.inventory_management.dto.OrderRequest;
import com.inventory.inventory_management.dto.OrderResponse;

import com.inventory.inventory_management.entity.Order;
import com.inventory.inventory_management.entity.OrderItem;
import com.inventory.inventory_management.entity.OrderStatus;
import com.inventory.inventory_management.entity.Product;

import com.inventory.inventory_management.repository.OrderRepository;
import com.inventory.inventory_management.repository.ProductRepository;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Product product;

    @BeforeEach
void setUp() {
    product = new Product();

    ReflectionTestUtils.setField(product, "id", 4L);

    product.setName("Laptop");
    product.setPrice(new BigDecimal("55000.00"));
    product.setQuantity(10);
}

    @Test
    void createOrderSuccessfully() {

        when(productRepository.findByIdForUpdate(4L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderRequest request = new OrderRequest();
        request.setCustomerName("John");
        request.setItems(List.of(createItemRequest(4L, 2)));

        OrderResponse response = orderService.createOrder(request);

        assertEquals("John", response.getCustomerName());
        assertEquals(OrderStatus.PLACED, response.getStatus());
        assertEquals(0, new BigDecimal("110000.00")
                .compareTo(response.getTotalAmount()));

        assertEquals(8, product.getQuantity());

        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldRejectOrderWhenStockIsInsufficient() {

        product.setQuantity(1);

        when(productRepository.findByIdForUpdate(4L))
                .thenReturn(Optional.of(product));

        OrderRequest request = new OrderRequest();
        request.setCustomerName("John");
        request.setItems(List.of(createItemRequest(4L, 2)));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        assertEquals(1, product.getQuantity());

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldRejectDuplicateProductsInSameOrder() {

        OrderRequest request = new OrderRequest();
        request.setCustomerName("John");

        request.setItems(List.of(
                createItemRequest(4L, 1),
                createItemRequest(4L, 2)
        ));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(productRepository, never()).findByIdForUpdate(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrderShouldRestoreStock() {

        Order order = new Order();
        order.setCustomerName("John");
        order.setStatus(OrderStatus.PLACED);
        order.setTotalAmount(new BigDecimal("110000.00"));

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("55000.00"));
        item.setSubtotal(new BigDecimal("110000.00"));

        order.addItem(item);

        product.setQuantity(8);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.findByIdForUpdate(4L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<OrderResponse> response =
                orderService.cancelOrder(1L);

        assertTrue(response.isPresent());
        assertEquals(
                OrderStatus.CANCELLED,
                response.get().getStatus()
        );

        assertEquals(10, product.getQuantity());
    }

    @Test
    void shouldRejectAlreadyCancelledOrder() {

        Order order = new Order();
        order.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.cancelOrder(1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(orderRepository, never()).save(any(Order.class));
    }

    private OrderItemRequest createItemRequest(
            Long productId, Integer quantity) {

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(productId);
        item.setQuantity(quantity);

        return item;
    }
}
