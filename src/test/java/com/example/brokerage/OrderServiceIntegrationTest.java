package com.example.brokerage;

import com.example.brokerage.dto.CreateCustomerRequest;
import com.example.brokerage.dto.CreateOrderRequest;
import com.example.brokerage.model.*;
import com.example.brokerage.repository.AssetRepository;
import com.example.brokerage.repository.CustomerRepository;
import com.example.brokerage.service.CustomerService;
import com.example.brokerage.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class OrderServiceIntegrationTest {

    @Autowired
    CustomerService customerService;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    AssetRepository assetRepository;

    @Autowired
    OrderService orderService;

    private String customerId;

    @AfterEach
    public void cleanup() {
        assetRepository.deleteAll();
        customerRepository.deleteAll();
    }

    @BeforeEach
    public void setup() {
        CreateCustomerRequest cReq = new CreateCustomerRequest();
        cReq.setUsername("testuser");
        cReq.setPassword("password");
        var customer = customerService.register(cReq);
        customerId = customer.getId();
        Asset tryAsset = new Asset(customerId, "TRY", BigDecimal.valueOf(1000), BigDecimal.valueOf(1000));
        assetRepository.save(tryAsset);
    }

    @Test
    public void buyOrderFlow() {
        CreateOrderRequest orderReq = new CreateOrderRequest();
        orderReq.setAssetName("ABC");
        orderReq.setOrderSide(OrderSide.BUY);
        orderReq.setSize(BigDecimal.valueOf(10));
        orderReq.setPrice(BigDecimal.valueOf(5));

        Order o = orderService.createOrder(customerId, orderReq);
        assertEquals(OrderStatus.PENDING, o.getStatus());

        Asset tryAsset = assetRepository.findByCustomerIdAndAssetName(customerId, "TRY").get();
        assertEquals(0, new BigDecimal("950").compareTo(tryAsset.getUsableSize()));

        o = orderService.matchOrder(o.getId());
        assertEquals(OrderStatus.MATCHED, o.getStatus());

        tryAsset = assetRepository.findByCustomerIdAndAssetName(customerId, "TRY").get();
        assertEquals(0, new BigDecimal("950").compareTo(tryAsset.getSize()));

        Asset abc = assetRepository.findByCustomerIdAndAssetName(customerId, "ABC").get();
        assertEquals(0, new BigDecimal("10").compareTo(abc.getSize()));
        assertEquals(0, new BigDecimal("10").compareTo(abc.getUsableSize()));
    }

    @Test
    public void sellOrderFlow() {
        Asset xyz = new Asset(customerId, "XYZ", BigDecimal.valueOf(50), BigDecimal.valueOf(50));
        assetRepository.save(xyz);

        CreateOrderRequest orderReq = new CreateOrderRequest();
        orderReq.setAssetName("XYZ");
        orderReq.setOrderSide(OrderSide.SELL);
        orderReq.setSize(BigDecimal.valueOf(20));
        orderReq.setPrice(BigDecimal.valueOf(2));

        Order o = orderService.createOrder(customerId, orderReq);
        assertEquals(OrderStatus.PENDING, o.getStatus());

        Asset assetBeforeMatch = assetRepository.findByCustomerIdAndAssetName(customerId, "XYZ").get();
        assertEquals(0, new BigDecimal("30").compareTo(assetBeforeMatch.getUsableSize()));

        o = orderService.matchOrder(o.getId());
        assertEquals(OrderStatus.MATCHED, o.getStatus());

        Asset xyzAfter = assetRepository.findByCustomerIdAndAssetName(customerId, "XYZ").get();
        assertEquals(0, new BigDecimal("30").compareTo(xyzAfter.getSize()));

        Asset tryAsset = assetRepository.findByCustomerIdAndAssetName(customerId, "TRY").get();
        assertEquals(0, new BigDecimal("1040").compareTo(tryAsset.getSize()));
        assertEquals(0, new BigDecimal("1040").compareTo(tryAsset.getUsableSize()));
    }
}