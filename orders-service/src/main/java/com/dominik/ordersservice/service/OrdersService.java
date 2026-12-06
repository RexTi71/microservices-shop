package com.dominik.ordersservice.service;

import com.dominik.ordersservice.exception.OrderCancelationException;
import com.dominik.ordersservice.exception.OrderNotFoundException;
import com.dominik.ordersservice.model.OrderStatus;
import com.dominik.ordersservice.model.dto.OrderCreateRequest;
import com.dominik.ordersservice.model.dto.OrderResponse;
import com.dominik.ordersservice.model.dto.ProductResponse;
import com.dominik.ordersservice.model.entity.Order;
import com.dominik.ordersservice.model.entity.OrderItem;
import com.dominik.ordersservice.repository.OrdersRepository;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrdersService {

    private final OrdersRepository repository;
    private final ProductClient productClient;

    public OrdersService(OrdersRepository repository,
                         ProductClient productClient){
        this.repository = repository;
        this.productClient = productClient;
    }

    public OrderResponse getOrderById(UUID id){
        return OrderResponse.from(repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id)));
    }
    public Page<OrderResponse> getOrders(@Nullable OrderStatus status, Pageable pageable){
        return status == null
                ? repository.findAll(pageable).map(OrderResponse::from)
                : repository.findAllByStatus(status, pageable).map(OrderResponse::from);
    }
    @Transactional
    public OrderResponse addOrder(List<OrderCreateRequest> requests){
        Map<UUID, Integer> requestQuantity = mergeQuantities(requests);

        List<ProductResponse> products = productClient.getProductsByIds(requests.stream()
                .map(OrderCreateRequest::productId)
                .toList());

        productClient.reserveProducts(requests);

        Order order = buildOrder(products, requestQuantity);
        Order createdOrder = repository.save(order);
        return OrderResponse.from(createdOrder);
    }

    @Transactional
    public String cancelOrder(UUID id){

        Order order = repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if(order.getStatus() == OrderStatus.CANCELLED){
            throw new OrderCancelationException("Order cannot be canceled twice");
        }

        List<OrderCreateRequest> products = order.getItems().stream()
                .map(i -> new OrderCreateRequest(i.getProductId(),i.getQuantity()))
                .toList();

        productClient.releaseProducts(products);

        order.setStatus(OrderStatus.CANCELLED);
        return "Successfully cancelled order";
    }
    private Map<UUID, Integer> mergeQuantities(List<OrderCreateRequest> requests){
        return requests.stream()
                .collect(Collectors.toMap(
                        OrderCreateRequest::productId,
                        OrderCreateRequest::quantity,
                        Integer::sum
        ));
    }

    private Order buildOrder(List<ProductResponse> products,
                             Map<UUID, Integer> requestQuantity){

        Order order = new Order();
        order.setStatus(OrderStatus.NEW);

        List<OrderItem> items = products.stream()
                .map(p -> OrderItem.builder()
                        .orders(order)
                        .productId(p.id())
                        .name(p.name())
                        .unitPrice(p.price())
                        .quantity(requestQuantity.get(p.id()))
                        .build()
                ).toList();

        order.setItems(items);
        order.setCost(calculateCost(items));
        return order;
    }

    private BigDecimal calculateCost(List<OrderItem> items){
        return items.stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
