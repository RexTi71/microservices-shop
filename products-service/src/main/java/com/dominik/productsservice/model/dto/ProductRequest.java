package com.dominik.productsservice.model.dto;

import com.dominik.productsservice.model.entity.Product;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Name cannot be blank")
        String name,
        @NotNull
        @Positive(message = "Price field must be a positive value")
        BigDecimal price,
        @NotNull
        @Positive(message = "Quantity field must be a positive value")
        Integer quantity) {
        public static Product from(ProductRequest request){
                Product product = new Product();
                product.setName(request.name());
                product.setPrice(request.price());
                product.setQuantity(request.quantity());
                return product;
        }
}
