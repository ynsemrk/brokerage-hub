package com.example.brokerage.service;

import com.example.brokerage.model.*;
import com.example.brokerage.repository.AssetRepository;
import com.example.brokerage.repository.OrderRepository;
import com.example.brokerage.dto.CreateOrderRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepo;
    private final AssetRepository assetRepo;

    public OrderService(OrderRepository orderRepo, AssetRepository assetRepo) {
        this.orderRepo = orderRepo;
        this.assetRepo = assetRepo;
    }

    @Transactional
    public Order createOrder(String effectiveCustomerId, CreateOrderRequest req) {
        String customerId = effectiveCustomerId;
        if (req.getCustomerId() != null && !req.getCustomerId().isBlank()) {
            customerId = req.getCustomerId();
        }

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setAssetName(req.getAssetName());
        order.setOrderSide(req.getOrderSide());
        order.setSize(req.getSize());
        order.setPrice(req.getPrice());
        order.setStatus(OrderStatus.PENDING);
        order.setCreateDate(LocalDateTime.now());

        if (req.getOrderSide() == OrderSide.BUY) {
            BigDecimal cost = req.getSize().multiply(req.getPrice());
            Asset tryAsset = assetRepo.findByCustomerIdAndAssetName(customerId, "TRY")
                    .orElseThrow(() -> new RuntimeException("TRY asset not found for customer"));
            if (tryAsset.getUsableSize().compareTo(cost) < 0) {
                throw new RuntimeException("Not enough usable TRY to create BUY order");
            }
            tryAsset.setUsableSize(tryAsset.getUsableSize().subtract(cost));
            assetRepo.save(tryAsset);
        } else {
            Asset assetToSell = assetRepo.findByCustomerIdAndAssetName(customerId, req.getAssetName())
                    .orElseThrow(() -> new RuntimeException("Asset to sell not found"));
            if (assetToSell.getUsableSize().compareTo(req.getSize()) < 0) {
                throw new RuntimeException("Not enough usable asset to create SELL order");
            }
            assetToSell.setUsableSize(assetToSell.getUsableSize().subtract(req.getSize()));
            assetRepo.save(assetToSell);
        }

        return orderRepo.save(order);
    }

    public List<Order> listOrders(String effectiveCustomerId, String customerIdFilter, LocalDateTime start, LocalDateTime end, boolean isAdmin) {
        String targetCustomer = effectiveCustomerId;
        if (isAdmin && customerIdFilter != null && !customerIdFilter.isBlank()) {
            targetCustomer = customerIdFilter;
        }
        if (start != null && end != null) {
            return orderRepo.findByCustomerIdAndCreateDateBetween(targetCustomer, start, end);
        } else {
            return orderRepo.findByCustomerId(targetCustomer);
        }
    }

    @Transactional
    public Order cancelOrder(String effectiveCustomerId, Long orderId, boolean isAdmin) {
        Order order = orderRepo.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (!isAdmin && !order.getCustomerId().equals(effectiveCustomerId)) {
            throw new RuntimeException("Not allowed to cancel this order");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only PENDING orders can be canceled");
        }

        if (order.getOrderSide() == OrderSide.BUY) {
            BigDecimal cost = order.getSize().multiply(order.getPrice());
            Asset tryAsset = assetRepo.findByCustomerIdAndAssetName(order.getCustomerId(), "TRY")
                    .orElseThrow(() -> new RuntimeException("TRY asset missing"));
            tryAsset.setUsableSize(tryAsset.getUsableSize().add(cost));
            assetRepo.save(tryAsset);
        } else {
            Asset asset = assetRepo.findByCustomerIdAndAssetName(order.getCustomerId(), order.getAssetName())
                    .orElseThrow(() -> new RuntimeException("Asset missing"));
            asset.setUsableSize(asset.getUsableSize().add(order.getSize()));
            assetRepo.save(asset);
        }

        order.setStatus(OrderStatus.CANCELED);
        return orderRepo.save(order);
    }

    @Transactional
    public Order matchOrder(Long orderId) {
        Order order = orderRepo.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only PENDING orders can be matched");
        }

        String customerId = order.getCustomerId();
        if (order.getOrderSide() == OrderSide.BUY) {
            BigDecimal cost = order.getSize().multiply(order.getPrice());
            Asset tryAsset = assetRepo.findByCustomerIdAndAssetName(customerId, "TRY")
                    .orElseThrow(() -> new RuntimeException("TRY asset not found"));
            if (tryAsset.getSize().compareTo(cost) < 0) {
                throw new RuntimeException("Total TRY size insufficient at match time");
            }
            tryAsset.setSize(tryAsset.getSize().subtract(cost));
            assetRepo.save(tryAsset);

            Asset bought = assetRepo.findByCustomerIdAndAssetName(customerId, order.getAssetName())
                    .orElseGet(() -> new Asset(customerId, order.getAssetName(), java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO));
            bought.setSize(bought.getSize().add(order.getSize()));
            bought.setUsableSize(bought.getUsableSize().add(order.getSize()));
            assetRepo.save(bought);
        } else {
            Asset asset = assetRepo.findByCustomerIdAndAssetName(customerId, order.getAssetName())
                    .orElseThrow(() -> new RuntimeException("Asset missing"));
            if (asset.getSize().compareTo(order.getSize()) < 0) {
                throw new RuntimeException("Total asset size insufficient at match time");
            }
            asset.setSize(asset.getSize().subtract(order.getSize()));
            assetRepo.save(asset);

            java.math.BigDecimal credit = order.getSize().multiply(order.getPrice());
            Asset tryAsset = assetRepo.findByCustomerIdAndAssetName(customerId, "TRY")
                    .orElseGet(() -> new Asset(customerId, "TRY", java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO));
            tryAsset.setSize(tryAsset.getSize().add(credit));
            tryAsset.setUsableSize(tryAsset.getUsableSize().add(credit));
            assetRepo.save(tryAsset);
        }

        order.setStatus(OrderStatus.MATCHED);
        return orderRepo.save(order);
    }
}
