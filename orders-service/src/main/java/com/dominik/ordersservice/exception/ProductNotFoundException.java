package com.dominik.ordersservice.exception;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProductNotFoundException extends NoSuchElementException {
    public ProductNotFoundException(String message){
        super(message);
    }
    public ProductNotFoundException(UUID id){
        super("Product with given id: " + id + " doesn't exist.");
    }
    public ProductNotFoundException(List<UUID> ids){
        super("Product with given ids:\n" + ids.stream().map(UUID::toString).collect(Collectors.joining(",\n")) + " doesn't exist.");

    }
}
