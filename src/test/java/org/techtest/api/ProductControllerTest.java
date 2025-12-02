package org.techtest.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.techtest.api.dto.CreateProductRequest;
import org.techtest.domain.Product;
import org.techtest.persistence.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductRepository repo;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateProduct() throws Exception {
        CreateProductRequest rq = new CreateProductRequest();
        rq.sku = "SKU123";
        rq.name = "Test Product";
        rq.price = 99.99;
        rq.availableQuantity = 10;

        Product savedProduct = new Product("SKU123", "Test Product", 99.99, 10);
        savedProduct.setId(1L);

        Mockito.when(repo.save(any(Product.class))).thenReturn(savedProduct);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SKU123"))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99.99))
                .andExpect(jsonPath("$.availableQuantity").value(10));
    }

    @Test
    void testGetBySkuFound() throws Exception {
        Product product = new Product("SKU123", "Test Product", 99.99, 10);
        product.setId(1L);

        Mockito.when(repo.findBySku("SKU123")).thenReturn(Optional.of(product));

        mockMvc.perform(get("/products/SKU123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SKU123"))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99.99))
                .andExpect(jsonPath("$.availableQuantity").value(10));
    }

    @Test
    void testGetBySkuNotFound() throws Exception {
        Mockito.when(repo.findBySku("NOT_EXIST")).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/NOT_EXIST"))
                .andExpect(status().isNotFound());
    }
}