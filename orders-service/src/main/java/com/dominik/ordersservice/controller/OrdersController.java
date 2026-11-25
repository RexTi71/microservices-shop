package com.dominik.ordersservice.controller;

import com.dominik.ordersservice.model.dto.ProductResponse;
import com.dominik.ordersservice.service.ProductClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrdersController {

    private final ProductClient productClient;
    public OrdersController(ProductClient productClient){
        this.productClient = productClient;
    }
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable("id")UUID id){
        return ResponseEntity.ok(productClient.getProductById(id));
    }
}
