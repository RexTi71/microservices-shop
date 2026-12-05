package com.dominik.productsservice.exception;

import java.util.UUID;

public class ProductStockException extends RuntimeException {
    public ProductStockException(UUID productId) {
        super("Insufficient quantity of product with id: " + productId);
    }
}
