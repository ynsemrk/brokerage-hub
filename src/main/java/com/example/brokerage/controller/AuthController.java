package com.example.brokerage.controller;

import com.example.brokerage.dto.*;
import com.example.brokerage.model.Customer;
import com.example.brokerage.security.JwtUtil;
import com.example.brokerage.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final CustomerService customerService;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthController(CustomerService cs, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.customerService = cs;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody CreateCustomerRequest req) {
        Customer c = customerService.register(req);
        return ResponseEntity.ok("Registered with id: " + c.getId());
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        Customer customer = customerService.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!encoder.matches(req.getPassword(), customer.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = jwtUtil.generateToken(customer.getId(), customer.getUsername());
        return ResponseEntity.ok(new LoginResponse(token));
    }
}
