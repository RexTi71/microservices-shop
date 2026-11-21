package com.dominik.productsservice.controller;

import com.dominik.productsservice.model.dto.ProductResponse;
import com.dominik.productsservice.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service){
        this.service = service;
    }

    @GetMapping("/")
    public ResponseEntity<Page<ProductResponse>> getProducts(
            @RequestParam(name = "page_number", required = false, defaultValue = "0") int pageNumber,
            @RequestParam(name = "page_size", required = false, defaultValue = "5")int pageSize){
        return ResponseEntity.ok(service.getProducts(pageNumber, pageSize));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable(name = "id") UUID id){
        return ResponseEntity.ok(service.getProductById(id));
    }
}
