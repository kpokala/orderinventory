package org.example.api;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.api.dto.CreateOrderRequest;
import org.example.domain.Order;
import org.example.domain.OrderItem;
import org.example.service.OrderService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateOrder() throws Exception {
        // Prepare request
        CreateOrderRequest.Item itemRequest = new CreateOrderRequest.Item();
        itemRequest.sku = "SKU123";
        itemRequest.quantity = 2;

        CreateOrderRequest request = new CreateOrderRequest();
        request.customerEmail = "customer@example.com";
        request.items = List.of(itemRequest);

        // Prepare mocked response
        OrderItem orderItem = new OrderItem("SKU123", 2);
        Order mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setCustomerEmail("customer@example.com");
        mockOrder.setItems(List.of(orderItem));

        Mockito.when(orderService.createOrder(any(), any())).thenReturn(mockOrder);

        // Perform request and verify
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerEmail").value("customer@example.com"))
                .andExpect(jsonPath("$.items[0].sku").value("SKU123"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void testGetOrder() throws Exception {
        // Prepare mocked response
        OrderItem orderItem = new OrderItem("SKU123", 2);
        Order mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setCustomerEmail("customer@example.com");
        mockOrder.setItems(List.of(orderItem));

        Mockito.when(orderService.findById(anyLong())).thenReturn(mockOrder);

        // Perform GET request and verify
        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerEmail").value("customer@example.com"))
                .andExpect(jsonPath("$.items[0].sku").value("SKU123"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }
}