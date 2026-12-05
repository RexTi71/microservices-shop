package com.dominik.ordersservice.model.dto;

import com.dominik.ordersservice.model.entity.OrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
    UUID productId,
    Integer quantity,
    String productName,
    BigDecimal unitPrice
){
    public static OrderItemResponse from(OrderItem item){
        return new OrderItemResponse(
                item.getProductId(),
                item.getQuantity(),
                item.getName(),
                item.getUnitPrice()
        );
    }
}
