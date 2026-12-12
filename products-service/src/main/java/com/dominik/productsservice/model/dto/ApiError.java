package com.dominik.productsservice.model.dto;

import java.time.Instant;

public record ApiError(
        String error,
        Instant occuredAt
) {
}
