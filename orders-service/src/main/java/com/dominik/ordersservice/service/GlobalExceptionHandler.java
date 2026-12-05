package com.dominik.ordersservice.service;

import com.dominik.ordersservice.exception.ProductNotFoundException;
import com.dominik.ordersservice.exception.ProductReservationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<String> handleElementNotFound(NoSuchElementException ex){
        logger.warn(ex.toString());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
    @ExceptionHandler(ProductReservationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<String> handleProductReservationException(ProductReservationException ex){
        logger.warn(ex.toString());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
    @ExceptionHandler(RestClientException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ResponseEntity<String> handleRestClient(RestClientException ex){
        logger.warn(ex.toString());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("There was a problem with product reservation, try again in a few minutes");
    }
    @ExceptionHandler(ResourceAccessException.class)
    @ResponseStatus(HttpStatus.REQUEST_TIMEOUT)
    public ResponseEntity<String> handleRequestTimeOut(ResourceAccessException ex){
        logger.warn("RestClient request timeout: {}",ex.toString());
        return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body("Request timeout");
    }
}
