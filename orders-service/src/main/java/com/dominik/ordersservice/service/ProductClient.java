package com.dominik.ordersservice.service;

import com.dominik.ordersservice.exception.ProductNotFoundException;
import com.dominik.ordersservice.exception.ProductReservationException;
import com.dominik.ordersservice.model.dto.OrderCreateRequest;
import com.dominik.ordersservice.model.dto.ProductResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.IOException;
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
                        .path("/batch")
                        .queryParam("ids",ids)
                        .build())
                .retrieve()
                .onStatus(status -> status.value() == 404,(request, response) ->{
                    throw new ProductNotFoundException(ids);
                })
                .body(new ParameterizedTypeReference<>() {});
    }

    public void reserveProducts(List<OrderCreateRequest> orderRequests){
        sendStockChange("/reserve", orderRequests);
    }

    public void releaseProducts(List<OrderCreateRequest> orderRequests){
        sendStockChange("/release", orderRequests);
    }

    private void sendStockChange(String uri, List<OrderCreateRequest> requests){
        restClient.patch()
                .uri(uri)
                .body(requests)
                .retrieve()
                .onStatus(status -> status.value() == 404, ((request, response) -> {
                    throw new ProductNotFoundException(readBody(response));
                }))
                .onStatus(status -> status.value() == 409 ,(request, response) -> {
                    throw new ProductReservationException(readBody(response));
                }).toBodilessEntity();
    }

    private String readBody(ClientHttpResponse response) throws IOException {
        return new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
    }
}
