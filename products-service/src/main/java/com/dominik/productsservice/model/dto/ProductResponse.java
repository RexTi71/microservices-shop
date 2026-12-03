package com.dominik.productsservice.model.dto;

import com.dominik.productsservice.model.entity.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        BigDecimal price,
        Integer quantity
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getProductId(),
                product.getName(),
                product.getPrice(),
                product.getQuantity());
    }
}
