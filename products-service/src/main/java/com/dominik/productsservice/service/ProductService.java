package com.dominik.productsservice.service;

import com.dominik.productsservice.exception.ProductNotFoundException;
import com.dominik.productsservice.model.dto.ProductResponse;
import com.dominik.productsservice.model.entity.Product;
import com.dominik.productsservice.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository){
        this.repository = repository;
    }

    public Page<ProductResponse> getProducts(int pageNumber, int pageSize){
        PageRequest pageRequest = PageRequest.of(pageNumber,pageSize);
        Page<ProductResponse> productResponse = repository.findAll(pageRequest)
                .map(ProductResponse::from);
        return productResponse;
    }
    public ProductResponse getProductById(UUID id){
        return repository.findById(id).map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
