package com.dominik.productsservice.service;

import com.dominik.productsservice.exception.ProductNotFoundException;
import com.dominik.productsservice.exception.ProductStockException;
import com.dominik.productsservice.model.dto.ApiError;
import jakarta.xml.bind.ValidationException;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request){
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                        .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));

        String details = String.join("; ", errors.values());
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, details);
        pd.setTitle("Validation error");
        pd.setProperty("errors", errors);
        logger.warn("Validation failed: {}", errors);
        return ResponseEntity.badRequest().body(pd);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleProductNotFound(ProductNotFoundException ex){
        return logError(ex, "Product with given id does not exist");
    }

    @ExceptionHandler(PropertyReferenceException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handlePropertyReference(PropertyReferenceException ex){
        return logError(ex);
    }

    @ExceptionHandler(ProductStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleProductStock(ProductStockException ex){
        return logError(ex, "There is not enough products with given id");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleIllegalArgument(IllegalArgumentException ex){
        return logError(ex);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleOtherExceptions(Exception ex){
        return logError(ex, "Server has encountered error");
    }

    private ApiError logError(Exception ex){
        logger.warn("Error occured: ", ex);
        return new ApiError(ex.getMessage(), Instant.now());
    }

    private ApiError logError(Exception ex, String errorMsg){
        logger.warn("Error occured: ", ex);
        return new ApiError(errorMsg, Instant.now());
    }
}
