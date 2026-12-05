package com.dominik.ordersservice.controller;

import com.dominik.ordersservice.model.dto.OrderCreateRequest;
import com.dominik.ordersservice.model.dto.OrderResponse;
import com.dominik.ordersservice.service.OrdersService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    private final OrdersService service;
    public OrdersController(OrdersService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> addOrder(@RequestBody List<OrderCreateRequest> requests){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addOrder(requests));
    }
}
