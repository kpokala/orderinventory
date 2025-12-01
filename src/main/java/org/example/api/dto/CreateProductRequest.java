package org.example.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreateProductRequest {
    @NotBlank public String sku;
    @NotBlank public String name;
    @NotNull public Double price;
    @NotNull @Min(0) public Integer availableQuantity;
}
