package com.dominik.ordersservice.controller;

import com.dominik.ordersservice.model.dto.ProductResponse;
import com.dominik.ordersservice.service.ProductClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProductsById(@RequestParam List<UUID> ids){
        return ResponseEntity.ok(productClient.getProductsByIds(ids));
    }
}
