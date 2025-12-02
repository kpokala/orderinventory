package org.techtest.persistence;

import org.techtest.domain.Order;
import org.techtest.domain.OrderItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void saveAndFindById() {
        // Arrange: create order
        Order order = new Order("customer@example.com");
        order = orderRepository.save(order); // save returns managed entity

        Long id = order.getId();

        // Act
        Optional<Order> found = orderRepository.findById(id);

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getCustomerEmail()).isEqualTo("customer@example.com");
    }

    @Test
    void findById_returnsEmpty_whenNotFound() {
        Optional<Order> found = orderRepository.findById(999L);
        assertThat(found).isEmpty();
    }

    @Test
    void save_orderWithItems() {
        // Arrange
        Order order = new Order("test@test.com");
        OrderItem item1 = new OrderItem("SKU1", 5);
        OrderItem item2 = new OrderItem("SKU2", 3);

        order.addItem(item1);
        order.addItem(item2);

        // Act
        Order saved = orderRepository.save(order);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getItems().get(0).getSku()).isEqualTo("SKU1");
    }
}