package org.techtest.service;

import org.techtest.domain.Order;
import org.techtest.persistence.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class FulfilmentServiceTest {

    private OrderRepository orderRepository;
    private FulfilmentService fulfilmentService;

    @BeforeEach
    void setup() {
        orderRepository = Mockito.mock(OrderRepository.class);
        fulfilmentService = new FulfilmentService(orderRepository);
    }

    @Test
    void testFulfilOrderAsync_orderFound() {
        // Given
        Order order = new Order("customer@example.com");
        order.setId(1L);
        order.setStatus(Order.Status.RESERVED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        fulfilmentService.fulfilOrderAsync(1L);
        assert(order.getStatus() == Order.Status.FULFILLED);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void testFulfilOrderAsync_orderNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());
        fulfilmentService.fulfilOrderAsync(99L);

        // Assert
        verify(orderRepository, never()).save(any());
    }

}