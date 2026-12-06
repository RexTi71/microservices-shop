package com.dominik.productsservice.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ProductQuantityRequest(
        @NotNull(message = "ProductId field cannot be empty")
        UUID productId,
        @NotNull(message = "Quantity field cannot be empty")
        @Min(value = 1, message = "Quantity must be above or equal to 1")
        Integer quantity
) {
}
