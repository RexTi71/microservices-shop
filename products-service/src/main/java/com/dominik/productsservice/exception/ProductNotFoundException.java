package com.dominik.productsservice.exception;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException{
    public ProductNotFoundException(UUID id){
        super("Product with given id: " + id + " doesn't exist");
    }
}
