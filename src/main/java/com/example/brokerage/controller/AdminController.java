package com.example.brokerage.controller;

import com.example.brokerage.model.Order;
import com.example.brokerage.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final OrderService orderService;

    public AdminController(OrderService os) {
        this.orderService = os;
    }

    @PostMapping("/orders/{id}/match")
    public ResponseEntity<?> matchOrder(@PathVariable Long id) {
        Order matched = orderService.matchOrder(id);
        return ResponseEntity.ok("Order matched: " + matched.getId());
    }
}
