package com.dominik.ordersservice.model.dto;

import java.util.UUID;

public record OrderCreateRequest(
    UUID productId,
    Integer quantity
) {
}
