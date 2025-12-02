package org.techtest.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CreateOrderRequest {
    @NotBlank @Email public String customerEmail;
    @NotEmpty public List<Item> items;
    public static class Item {
        @NotBlank public String sku;
        @NotNull public Integer quantity;
    }
}
