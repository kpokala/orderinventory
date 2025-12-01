package org.example.api;

import org.example.api.dto.CreateOrderRequest;
import org.example.domain.Order;
import org.example.domain.OrderItem;
import org.example.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    public OrderController(OrderService orderService) { this.orderService = orderService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@Valid @RequestBody CreateOrderRequest rq) {
        List<OrderItem> items = rq.items.stream().map(i -> new OrderItem(i.sku, i.quantity)).collect(Collectors.toList());
        return orderService.createOrder(rq.customerEmail, items);
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable Long id) {
        return orderService.findById(id);
    }
}
