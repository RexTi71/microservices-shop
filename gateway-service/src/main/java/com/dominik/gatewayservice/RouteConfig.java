package com.dominik.gatewayservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

@Configuration
public class RouteConfig {
    @Bean
    public RouterFunction<ServerResponse> ordersRoute(
            @Value("${ORDERS_SERVICE_URL:http://orders-service:8083}") String ordersUrl){
        return route("orders")
                .route(path("/api/orders/**"), http())
                .before(uri(ordersUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> productsRoute(
            @Value("${PRODUCTS_SERVICE_URL:http://products-service:8082}") String productsUrl){
        return route("products")
                .route(path("/api/products/**"), http())
                .before(uri(productsUrl))
                .build();
    }
}
