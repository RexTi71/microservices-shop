package com.dominik.productsservice.model.dto;

import com.dominik.productsservice.model.entity.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank(message = "Name cannot be blank")
        String name,
        @NotNull
        @DecimalMin(value = "0.0", inclusive = false, message = "Price needs to be greater than zero")
        BigDecimal price) {
        public static Product from(CreateProductRequest request){
                Product product = new Product();
                product.setName(request.name());
                product.setPrice(request.price());
                return product;
        }
}
