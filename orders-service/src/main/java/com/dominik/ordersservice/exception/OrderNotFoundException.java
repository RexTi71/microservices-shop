package com.dominik.ordersservice.exception;

import java.util.NoSuchElementException;
import java.util.UUID;

public class OrderNotFoundException extends NoSuchElementException {
    public OrderNotFoundException(UUID id) {
        super("Order with given id: " + id + " does not exist");
    }
}
