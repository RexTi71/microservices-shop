package com.dominik.productsservice.service;

import com.dominik.productsservice.exception.ProductNotFoundException;
import com.dominik.productsservice.exception.ProductStockException;
import com.dominik.productsservice.model.dto.*;
import com.dominik.productsservice.model.entity.Product;
import com.dominik.productsservice.repository.ProductRepository;
import com.dominik.productsservice.specification.ProductsSpec;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository){
        this.repository = repository;
    }

    public Page<ProductResponse> getProducts(
            ProductFilters filters,
            Pageable pageable){

        PredicateSpecification<Product> spec = PredicateSpecification.allOf(
                ProductsSpec.maxPrice(filters.maxPrice()),
                ProductsSpec.minPrice(filters.minPrice()),
                ProductsSpec.withName(filters.name())
        );

         return repository.findAll(Specification.where(spec), pageable)
                .map(ProductResponse::from);
    }

    public ProductResponse getProductById(UUID id){
        return repository.findById(id).map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<ProductResponse> getProductsByIds(List<UUID> ids){
        return repository.findAllById(ids).stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse addProduct(ProductRequest request){
        Product product = ProductRequest.from(request);
        return ProductResponse.from(repository.save(product));
    }

    public List<ProductResponse> addProducts(List<ProductRequest> requests){
        List<Product> newProducts = requests.stream()
                .map(ProductRequest::from)
                .toList();

        return repository.saveAll(newProducts).stream()
                .map(ProductResponse::from)
                .toList();
    }

    public void deleteProductById(UUID id){
        repository.deleteById(id);
    }
    @Transactional
    public ProductResponse putProductById(UUID id, ProductRequest request){
        Product oldProduct = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        oldProduct.setName(request.name());
        oldProduct.setPrice(request.price());

        return ProductResponse.from(oldProduct);
    }

    @Transactional
    public void reserveProducts(List<ProductQuantityRequest> requests){
        updateStock(requests, repository::reserveProducts);
    }

    @Transactional
    public void releaseProducts(List<ProductQuantityRequest> requests){
        updateStock(requests, repository::releaseProducts);
    }

    private void updateStock(List<ProductQuantityRequest> requests,
                             BiFunction<UUID, Integer, Integer> operation){
        requests.forEach(req -> {
            int updatedRows = operation.apply(req.productId(), req.quantity());
            handleUpdateResult(updatedRows, req);
        });
    }
    private void handleUpdateResult(int updatedRows, ProductQuantityRequest request){
        UUID productId = request.productId();
        if(updatedRows == 0){
            if(repository.findById(productId).isEmpty()){
                throw new ProductNotFoundException(productId);
            }
            throw new ProductStockException(productId);
        }
    }

    @Transactional
    public ProductResponse patchProductById(UUID id, UpdateProductRequest request){
        Product oldProduct = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if(request.name() == null && request.price() == null){
            throw new IllegalArgumentException("Fields cannot be null");
        }
        if(request.name() != null){
            oldProduct.setName(request.name());
        }
        if(request.price() != null){
            oldProduct.setPrice(request.price());
        }
        if(request.quantity() != null){
            oldProduct.setQuantity(request.quantity());
        }

        return ProductResponse.from(oldProduct);

    }
}
