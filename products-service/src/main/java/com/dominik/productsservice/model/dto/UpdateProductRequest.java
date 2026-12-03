package com.dominik.productsservice.model.dto;

import java.math.BigDecimal;

public record UpdateProductRequest(
        String name,
        BigDecimal price,
        Integer quantity
        ) {
}
