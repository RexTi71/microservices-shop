package com.dominik.ordersservice.repository;

import com.dominik.ordersservice.model.OrderStatus;
import com.dominik.ordersservice.model.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrdersRepository extends JpaRepository<Order, UUID> {
    Page<Order> findAllByStatus(OrderStatus status, Pageable pageable);
}
