package com.dominik.productsservice.model.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductFilters(
        @PositiveOrZero BigDecimal minPrice,
        @PositiveOrZero BigDecimal maxPrice,
        String name
) {
}
