package com.example.brokerage.repository;

import com.example.brokerage.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findByCustomerIdAndAssetName(String customerId, String assetName);
    List<Asset> findByCustomerId(String customerId);
}
