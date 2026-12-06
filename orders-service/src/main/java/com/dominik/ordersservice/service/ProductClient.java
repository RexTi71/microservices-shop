package com.dominik.ordersservice.service;

import com.dominik.ordersservice.exception.ProductNotFoundException;
import com.dominik.ordersservice.exception.ProductReservationException;
import com.dominik.ordersservice.model.dto.OrderCreateRequest;
import com.dominik.ordersservice.model.dto.ProductResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class ProductClient {
    private final RestClient restClient;

    public ProductClient(RestClient restClient){
        this.restClient = restClient;
    }

    public ProductResponse getProductById(UUID id){
    return restClient.get()
            .uri("/{id}", id)
            .retrieve()
            .onStatus(status->status.value() == 404,(request, response) ->{
                throw new ProductNotFoundException(id);
            })
            .body(ProductResponse.class);
    }
    public List<ProductResponse> getProductsByIds(List<UUID> ids){
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("ids",ids)
                        .build())
                .retrieve()
                .onStatus(status -> status.value() == 404,(request, response) ->{
                    throw new ProductNotFoundException(ids);
                })
                .body(new ParameterizedTypeReference<>() {});
    }
    public void reserveProducts(List<OrderCreateRequest> orderRequests){
        restClient.patch()
                .uri("/reserve")
                .body(orderRequests)
                .retrieve()
                .onStatus(status -> status.value() == 404, ((request, response) -> {
                    throw new ProductNotFoundException(new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8));
                }))
                .onStatus(status -> status.value() == 409 ,(request, response) -> {
                    throw new ProductReservationException(new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8));
                }).toBodilessEntity();

    }
    public void releaseProducts(List<OrderCreateRequest> orderRequests){
        restClient.patch()
                .uri("/release")
                .body(orderRequests)
                .retrieve()
                .onStatus(status -> status.value() == 404, ((request, response) -> {
                    throw new ProductNotFoundException(new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8));
                }))
                .onStatus(status -> status.value() == 409 ,(request, response) -> {
                    throw new ProductReservationException(new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8));
                }).toBodilessEntity();

    }
}
