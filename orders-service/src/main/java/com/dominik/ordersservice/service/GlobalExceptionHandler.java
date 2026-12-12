package com.dominik.ordersservice.service;


import com.dominik.ordersservice.exception.OrderCancelationException;
import com.dominik.ordersservice.exception.ProductReservationException;
import com.dominik.ordersservice.model.dto.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleElementNotFound(NoSuchElementException ex){
        return logError(ex);
    }

    @ExceptionHandler(OrderCancelationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleOrderCancel(OrderCancelationException ex){
        return logError(ex);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail handleMethodValidation(HandlerMethodValidationException ex) {
        List<String> messages = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream())
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, String.join("; ", messages));
        pd.setTitle("Validation error");
        pd.setProperty("errors", messages);
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex){
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));

        String details = String.join("; ", errors.values());
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, details);
        pd.setTitle("Validation error");
        pd.setProperty("errors", errors);
        logger.warn("Validation failed: {}", errors);
        return pd;
    }

    @ExceptionHandler(ProductReservationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleProductReservationException(ProductReservationException ex){
        return logError(ex);
    }

    @ExceptionHandler(RestClientException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ApiError handleRestClient(RestClientException ex){
        return logError(ex, "There was a problem with product reservation, try again in a few minutes");
    }

    @ExceptionHandler(ResourceAccessException.class)
    @ResponseStatus(HttpStatus.REQUEST_TIMEOUT)
    public ApiError handleRequestTimeOut(ResourceAccessException ex){
       return logError(ex, "Request timeout");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleRest(Exception ex){
        return logError(ex, "There is a problem on server side try again later");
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
