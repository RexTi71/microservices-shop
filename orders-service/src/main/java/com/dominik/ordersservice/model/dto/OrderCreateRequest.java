package com.dominik.ordersservice.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record OrderCreateRequest(
    @NotNull(message = "ProductId field cannot be empty.")
    UUID productId,
    @NotNull(message = "Quantity field cannot be empty.")
    @Min(value = 1, message = "Quantity must be equal or higher than 1.")
    Integer quantity
) {
}
