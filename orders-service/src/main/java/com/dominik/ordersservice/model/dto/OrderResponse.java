package com.dominik.ordersservice.model.dto;

import com.dominik.ordersservice.model.OrderStatus;
import com.dominik.ordersservice.model.entity.Order;
import com.dominik.ordersservice.model.entity.OrderItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        OrderStatus status,
        BigDecimal cost,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order order){
        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getCost(),
                order.getItems().stream()
                        .map(OrderItemResponse::from)
                        .toList()
        );
    }
}
