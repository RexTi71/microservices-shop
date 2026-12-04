package com.dominik.ordersservice.model.dto;

import com.dominik.ordersservice.model.OrderStatus;
import com.dominik.ordersservice.model.entity.OrderItem;

import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        OrderStatus status,
        List<OrderItem> items
) {
}
