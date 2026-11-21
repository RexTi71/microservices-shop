package com.dominik.productsservice.service;

import com.dominik.productsservice.exception.ProductNotFoundException;
import com.dominik.productsservice.model.Product;
import com.dominik.productsservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository){
        this.repository = repository;
    }

    public List<Product> getProducts(){
        return repository.findAll();
    }
    public Product getProductById(UUID id){
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }
}
