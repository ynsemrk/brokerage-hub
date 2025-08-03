package com.example.brokerage.dto;

import com.example.brokerage.model.OrderSide;
import com.example.brokerage.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderResponse {
    private Long id;
    private String assetName;
    private OrderSide orderSide;
    private BigDecimal size;
    private BigDecimal price;
    private OrderStatus status;
    private LocalDateTime createDate;
    private String customerId;

    public OrderResponse(Long id, String assetName, OrderSide orderSide, BigDecimal size, BigDecimal price, OrderStatus status, LocalDateTime createDate, String customerId) {
        this.id = id;
        this.assetName = assetName;
        this.orderSide = orderSide;
        this.size = size;
        this.price = price;
        this.status = status;
        this.createDate = createDate;
        this.customerId = customerId;
    }

    public Long getId() { return id; }
    public String getAssetName() { return assetName; }
    public OrderSide getOrderSide() { return orderSide; }
    public BigDecimal getSize() { return size; }
    public BigDecimal getPrice() { return price; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreateDate() { return createDate; }
    public String getCustomerId() { return customerId; }
}
