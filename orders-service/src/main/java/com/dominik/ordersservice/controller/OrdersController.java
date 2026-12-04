package com.dominik.ordersservice.controller;

import com.dominik.ordersservice.model.dto.OrderCreateRequest;
import com.dominik.ordersservice.model.dto.OrderResponse;
import com.dominik.ordersservice.model.dto.ProductResponse;
import com.dominik.ordersservice.service.OrdersService;
import com.dominik.ordersservice.service.ProductClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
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
