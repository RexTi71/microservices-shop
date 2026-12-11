package com.dominik.ordersservice.service;

import com.dominik.ordersservice.exception.OrderCancelationException;
import com.dominik.ordersservice.model.OrderStatus;
import com.dominik.ordersservice.model.dto.OrderCreateRequest;
import com.dominik.ordersservice.model.dto.ProductResponse;
import com.dominik.ordersservice.model.entity.Order;
import com.dominik.ordersservice.model.entity.OrderItem;
import com.dominik.ordersservice.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@DataJpaTest
@Import(OrdersService.class)
class OrdersServiceTest {

    @Autowired
    private OrdersRepository repository;

    @Autowired
    private OrdersService service;

    @MockitoBean
    private ProductClient productClient;

    @Autowired
    private TestEntityManager em;

    private UUID waterId;
    private UUID milkId;
    private List<OrderCreateRequest> createRequests;
    @BeforeEach
    public void setUp(){
        waterId = UUID.randomUUID();
        milkId = UUID.randomUUID();

        createRequests = List.of(
                new OrderCreateRequest(waterId, 2),
                new OrderCreateRequest(milkId, 2));
    }
    @Test
    void addOrder_whenValidRequest_savesOrderToDatabase() {

        when(productClient.getProductsByIds(anyList()))
                .thenReturn(List.of(
                        new ProductResponse(waterId, "Water", BigDecimal.valueOf(25),4),
                        new ProductResponse(milkId, "Milk", BigDecimal.valueOf(35),2)
                        ));


        service.addOrder(createRequests);
        List<Order> orders = repository.findAll();
        assertEquals(1, orders.size());

        Order order = orders.getFirst();
        assertEquals(2, order.getItems().size());
        assertEquals(OrderStatus.NEW, order.getStatus());

        OrderItem water = order.getItems().stream()
                .filter(i -> i.getProductId().equals(waterId))
                .findFirst().orElseThrow();
        assertEquals(0, BigDecimal.valueOf(25).compareTo(water.getUnitPrice()));
        assertEquals(2, water.getQuantity());
    }

    @Test
    void addOrder_whenValidRequest_calculatesCorrectCost(){
        when(productClient.getProductsByIds(anyList()))
                .thenReturn(List.of(
                        new ProductResponse(waterId, "Water", BigDecimal.valueOf(25),4),
                        new ProductResponse(milkId, "Milk", BigDecimal.valueOf(35),2)
                ));

        service.addOrder(createRequests);

        assertEquals(BigDecimal.valueOf(120), repository.findAll().getFirst().getCost());
    }

    @Test
    void cancelOrder_whenValidRequest_changesStatusToCancelled(){
        Order order = new Order();
        order.setStatus(OrderStatus.NEW);
        order.setItems(List.of(
                new OrderItem(null, order, waterId, "Water", 4, BigDecimal.valueOf(25)),
                new OrderItem(null, order, milkId, "Milk", 2, BigDecimal.valueOf(35))
                ));
        order.setCost(BigDecimal.valueOf(120));
        UUID savedOrderId = repository.save(order).getId();

        em.flush();
        em.clear();

        doNothing().when(productClient).releaseProducts(anyList());
        service.cancelOrder(savedOrderId);

        em.flush();
        em.clear();

        Order changedOrder = repository.findAll().getFirst();
        assertEquals(OrderStatus.CANCELLED, changedOrder.getStatus());
    }
    @Test
    void cancelOrder_whenAlreadyCanceled_throwsOrderCancellationException() {
        Order order = new Order();
        order.setStatus(OrderStatus.CANCELLED);
        order.setItems(List.of(
                new OrderItem(null, order, waterId, "Water", 4, BigDecimal.valueOf(25)),
                new OrderItem(null, order, milkId, "Milk", 2, BigDecimal.valueOf(35))
        ));
        order.setCost(BigDecimal.valueOf(120));
        repository.save(order);

        em.flush();
        em.clear();
        UUID savedOrderId = repository.findAll().getFirst().getId();
        assertThrows(OrderCancelationException.class,
                    () -> service.cancelOrder(savedOrderId));
    }
}