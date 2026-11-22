package com.dominik.productsservice.service;

import com.dominik.productsservice.exception.ProductNotFoundException;
import com.dominik.productsservice.model.dto.CreateProductRequest;
import com.dominik.productsservice.model.dto.ProductSort;
import com.dominik.productsservice.model.dto.ProductResponse;
import com.dominik.productsservice.model.entity.Product;
import com.dominik.productsservice.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository){
        this.repository = repository;
    }

    public Page<ProductResponse> getProducts(int pageNumber, int pageSize, ProductSort productSort){
        Pageable pageRequest;

        if(productSort.direction() != null){
            Sort sort = productSort.direction().equals("desc")
                    ? Sort.by(productSort.name()).descending()
                    : Sort.by(productSort.name()).ascending();
            pageRequest = PageRequest.of(pageNumber, pageSize, sort);
        }else{
            pageRequest = PageRequest.of(pageNumber, pageSize);
        }

         return repository.findAll(pageRequest)
                .map(ProductResponse::from);
    }

    public ProductResponse getProductById(UUID id){
        return repository.findById(id).map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductResponse addProduct(CreateProductRequest request){
        Product product = CreateProductRequest.from(request);
        return ProductResponse.from(repository.save(product));
    }

    public void deleteProductById(UUID id){
        repository.deleteById(id);
    }
}
