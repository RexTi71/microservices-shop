package com.dominik.ordersservice.model.dto;

import java.time.Instant;

public record ApiError(
        String error,
        Instant occuredAt
) {
}
