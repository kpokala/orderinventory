package org.techtest.service;

import org.techtest.domain.Order;
import org.techtest.domain.OrderItem;
import org.techtest.domain.Product;
import org.techtest.persistence.OrderRepository;
import org.techtest.persistence.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class OrderService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final FulfilmentService fulfilmentService;

    public OrderService(ProductRepository productRepository, OrderRepository orderRepository, FulfilmentService fulfilmentService) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.fulfilmentService = fulfilmentService;
    }

    @Transactional
    public Order createOrder(String customerEmail, List<OrderItem> items) {
        // Reserve stock atomically

        for (OrderItem it : items) {
            Product p = productRepository.findBySku(it.getSku())
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Product not found: " + it.getSku()));
            if (p.getAvailableQuantity() < it.getQuantity()) {
                throw new ResponseStatusException(CONFLICT, "Insufficient stock for: " + it.getSku());
            }
            p.setAvailableQuantity(p.getAvailableQuantity() - it.getQuantity());
            productRepository.save(p);
        }

        Order order = new Order(customerEmail);
        for (OrderItem it : items) order.addItem(new OrderItem(it.getSku(), it.getQuantity()));
        order.setStatus(Order.Status.RESERVED);
        order = orderRepository.save(order);

        // trigger async fulfilment
        fulfilmentService.fulfilOrderAsync(order.getId());

        return order;
    }

    public Order findById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
}
