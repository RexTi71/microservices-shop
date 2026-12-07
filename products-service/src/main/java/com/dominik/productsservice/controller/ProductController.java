package com.dominik.productsservice.controller;

import com.dominik.productsservice.model.dto.*;
import com.dominik.productsservice.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service){
        this.service = service;
    }

    @GetMapping("/all")
    public ResponseEntity<Page<ProductResponse>> getProducts(@ParameterObject ProductSort productSort,
                                                             @RequestParam(name = "page_number", required = false, defaultValue = "0") int pageNumber,
                                                             @RequestParam(name = "page_size", required = false, defaultValue = "5")int pageSize) {
        return ResponseEntity.ok(service.getProducts(pageNumber, pageSize, productSort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable(name = "id") UUID id){
        return ResponseEntity.ok(service.getProductById(id));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProductsByIds(
            @RequestParam(name = "ids")
            @NotEmpty
            @Size(max = 50, message = "Maximum amount of ids in one query is 50") List<UUID> ids){
        return ResponseEntity.ok(service.getProductsByIds(ids));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> addProduct(@Valid @RequestBody ProductRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addProduct(request));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<ProductResponse>> addProducts(@RequestBody List<@Valid ProductRequest> requests){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addProducts(requests));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProductById(@PathVariable(name = "id") UUID id){
        service.deleteProductById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Deleted product");
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> putProductById(@PathVariable("id") UUID id,
                                                          @Valid @RequestBody ProductRequest request){
        return ResponseEntity.ok(service.putProductById(id, request));
    }
    @PatchMapping("/reserve")
    public ResponseEntity<Void> reserveProducts(@RequestBody List<@Valid ProductQuantityRequest> requests){
        service.reserveProducts(requests);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
    @PatchMapping("/release")
    public ResponseEntity<Void> releaseProducts(@RequestBody List<@Valid ProductQuantityRequest> requests){
        service.releaseProducts(requests);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> patchProductById(@PathVariable("id") UUID id,
                                                            @Valid @RequestBody UpdateProductRequest request){
        return ResponseEntity.ok(service.patchProductById(id, request));
    }
}
