package com.dominik.ordersservice.controller;

import com.dominik.ordersservice.model.OrderStatus;
import com.dominik.ordersservice.model.dto.OrderCreateRequest;
import com.dominik.ordersservice.model.dto.OrderResponse;
import com.dominik.ordersservice.model.entity.Order;
import com.dominik.ordersservice.service.OrdersService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    private final OrdersService service;
    public OrdersController(OrdersService service){
        this.service = service;
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable("id") UUID id){
        return ResponseEntity.ok(service.getOrderById(id));
    }
    @GetMapping
    public Page<OrderResponse> getOrders(
            @RequestParam(name = "status", required = false)OrderStatus status,
            @ParameterObject Pageable pageable
            ){
        return service.getOrders(status, pageable);
    }
    @PostMapping
    public ResponseEntity<OrderResponse> addOrder(
            @NotEmpty(message = "List cannot be empty")
            @RequestBody List<@Valid OrderCreateRequest> requests){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addOrder(requests));
    }
    @PostMapping("/{id}/cancel")
    public ResponseEntity<String> cancelOrder(@PathVariable("id") UUID id){
        return ResponseEntity.ok(service.cancelOrder(id));
    }
}
