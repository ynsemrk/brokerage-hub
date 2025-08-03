package com.example.brokerage.service;

import com.example.brokerage.model.Customer;
import com.example.brokerage.repository.CustomerRepository;
import com.example.brokerage.dto.CreateCustomerRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final PasswordEncoder encoder;

    public CustomerService(CustomerRepository repo, PasswordEncoder encoder) {
        this.customerRepository = repo;
        this.encoder = encoder;
    }

    public Customer register(CreateCustomerRequest req) {
        if (customerRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new RuntimeException("Username already taken");
        }
        Customer c = new Customer();
        c.setUsername(req.getUsername());
        c.setPassword(encoder.encode(req.getPassword()));
        return customerRepository.save(c);
    }

    public Optional<Customer> findByUsername(String username) {
        return customerRepository.findByUsername(username);
    }

    public Optional<Customer> findById(String id) {
        return customerRepository.findById(id);
    }
}
