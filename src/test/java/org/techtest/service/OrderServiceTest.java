package org.techtest.service;

import org.techtest.domain.Order;
import org.techtest.domain.OrderItem;
import org.techtest.domain.Product;
import org.techtest.persistence.OrderRepository;
import org.techtest.persistence.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.http.HttpStatus.*;

public class OrderServiceTest {

    private ProductRepository productRepository;
    private OrderRepository orderRepository;
    private FulfilmentService fulfilmentService;
    private OrderService orderService;

    @BeforeEach
    void setup() {
        productRepository = Mockito.mock(ProductRepository.class);
        orderRepository = Mockito.mock(OrderRepository.class);
        fulfilmentService = Mockito.mock(FulfilmentService.class);

        orderService = new OrderService(productRepository, orderRepository, fulfilmentService);
    }

    @Test
    void testCreateOrder_success() {
        OrderItem item = new OrderItem("SKU123", 2);

        Product product = new Product("SKU123", "Test Product", 10.0, 10);
        product.setId(1L);

        Mockito.when(productRepository.findBySku("SKU123")).thenReturn(Optional.of(product));

        Order savedOrder = new Order("customer@example.com");
        savedOrder.addItem(new OrderItem("SKU123", 2));
        savedOrder.setStatus(Order.Status.RESERVED);
        savedOrder.setId(99L);

        Mockito.when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order result = orderService.createOrder("customer@example.com", List.of(item));

        assertNotNull(result);
        assertEquals(99L, result.getId());
        assertEquals(Order.Status.RESERVED, result.getStatus());
        assertEquals(1, result.getItems().size());
        assertEquals("SKU123", result.getItems().get(0).getSku());
        assertEquals(2, result.getItems().get(0).getQuantity());

        assertEquals(8, product.getAvailableQuantity());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);

        Mockito.verify(orderRepository, Mockito.times(1))
                .save(any(Order.class));

        Mockito.verify(fulfilmentService, Mockito.times(1)).fulfilOrderAsync(99L);
    }


    @Test
    void testCreateOrder_productNotFound() {
        Mockito.when(productRepository.findBySku("X")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                orderService.createOrder("a@b.com", List.of(new OrderItem("X", 1)))
        );

        assertEquals(NOT_FOUND, ex.getStatusCode());

        Mockito.verify(productRepository, Mockito.never()).save(any());
        Mockito.verify(orderRepository, Mockito.never()).save(any());
        Mockito.verify(fulfilmentService, Mockito.never()).fulfilOrderAsync(anyLong());
    }


    @Test
    void testCreateOrder_insufficientStock() {
        Product product = new Product("SKU1", "Test", 5.0, 1);
        product.setId(10L);

        Mockito.when(productRepository.findBySku("SKU1"))
                .thenReturn(Optional.of(product));

        OrderItem item = new OrderItem("SKU1", 5);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                orderService.createOrder("a@b.com", List.of(item))
        );

        assertEquals(CONFLICT, ex.getStatusCode());

        Mockito.verify(productRepository, Mockito.never()).save(any());
        Mockito.verify(orderRepository, Mockito.never()).save(any());
        Mockito.verify(fulfilmentService, Mockito.never()).fulfilOrderAsync(anyLong());
    }


    @Test
    void testFindById_found() {
        Order order = new Order("x@example.com");
        order.setId(123L);

        Mockito.when(orderRepository.findById(123L)).thenReturn(Optional.of(order));

        Order result = orderService.findById(123L);

        assertEquals(123L, result.getId());
    }

    @Test
    void testFindById_notFound() {
        Mockito.when(orderRepository.findById(50L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                orderService.findById(50L)
        );

        assertEquals(NOT_FOUND, ex.getStatusCode());
    }
}