package com.example.brokerage.dto;

import com.example.brokerage.model.OrderSide;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreateOrderRequest {
    private String customerId;

    @NotNull
    private String assetName;

    @NotNull
    private OrderSide orderSide;

    @NotNull
    private BigDecimal size;

    @NotNull
    private BigDecimal price;

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }
    public OrderSide getOrderSide() { return orderSide; }
    public void setOrderSide(OrderSide orderSide) { this.orderSide = orderSide; }
    public BigDecimal getSize() { return size; }
    public void setSize(BigDecimal size) { this.size = size; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
