package com.example.brokerage.controller;

import com.example.brokerage.dto.*;
import com.example.brokerage.model.Order;
import com.example.brokerage.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService os) {
        this.orderService = os;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestBody CreateOrderRequest req,
            Authentication auth,
            HttpServletRequest request
    ) {
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String effectiveCustomerId = (String) request.getAttribute("customerId");
        Order created = orderService.createOrder(effectiveCustomerId, req);
        return ResponseEntity.ok(convert(created));
    }

    @GetMapping
    public ResponseEntity<?> listOrders(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            Authentication auth,
            HttpServletRequest request
    ) {
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String effectiveCustomerId = (String) request.getAttribute("customerId");
        List<Order> orders = orderService.listOrders(effectiveCustomerId, customerId, start, end, isAdmin);
        List<OrderResponse> resp = orders.stream().map(this::convert).collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelOrder(
            @PathVariable Long id,
            Authentication auth,
            HttpServletRequest request
    ) {
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String effectiveCustomerId = (String) request.getAttribute("customerId");
        Order updated = orderService.cancelOrder(effectiveCustomerId, id, isAdmin);
        return ResponseEntity.ok(convert(updated));
    }

    private OrderResponse convert(Order o) {
        return new OrderResponse(o.getId(), o.getAssetName(), o.getOrderSide(),
                o.getSize(), o.getPrice(), o.getStatus(), o.getCreateDate(), o.getCustomerId());
    }
}
