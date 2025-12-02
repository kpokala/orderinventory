package org.techtest.service;

import org.techtest.domain.Order;
import org.techtest.persistence.OrderRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class
FulfilmentService {
    private final OrderRepository orderRepository;

    public FulfilmentService(OrderRepository orderRepository) { this.orderRepository = orderRepository; }

    @Async
    @Transactional
    public void fulfilOrderAsync(Long orderId) {
        try {
            // simulate processing delay 100-300 ms
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 301));
            orderRepository.findById(orderId).ifPresent(o -> {
                o.setStatus(Order.Status.FULFILLED);
                orderRepository.save(o);
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
