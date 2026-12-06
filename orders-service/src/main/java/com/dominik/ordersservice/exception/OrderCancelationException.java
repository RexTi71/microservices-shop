package com.dominik.ordersservice.exception;

public class OrderCancelationException extends RuntimeException {
    public OrderCancelationException(String message) {
        super(message);
    }
}
