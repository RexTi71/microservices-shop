package com.dominik.productsservice.model.dto;

import java.util.UUID;

public record ReserveProductRequest(
        UUID productId,
        Integer quantity
) {
}
