package com.example.brokerage.repository;

import com.example.brokerage.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdAndCreateDateBetween(String customerId, LocalDateTime start, LocalDateTime end);
    List<Order> findByCustomerId(String customerId);
}
