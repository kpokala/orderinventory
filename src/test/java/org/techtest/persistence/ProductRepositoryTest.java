package org.techtest.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.techtest.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void findBySku_returnsProduct_whenSkuExists() {
        // Arrange
        Product p = new Product("SKU123", "Test Product", 100.0, 10);
        productRepository.save(p);

        // Act
        Optional<Product> result = productRepository.findBySku("SKU123");

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSku()).isEqualTo("SKU123");
    }

    @Test
    void findBySku_returnsEmpty_whenSkuDoesNotExist() {
        // Act
        Optional<Product> result = productRepository.findBySku("NOPE");

        // Assert
        assertThat(result).isEmpty();
    }
}