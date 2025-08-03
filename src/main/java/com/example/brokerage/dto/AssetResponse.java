package com.example.brokerage.dto;

import java.math.BigDecimal;

public class AssetResponse {
    private String assetName;
    private BigDecimal size;
    private BigDecimal usableSize;

    public AssetResponse(String assetName, BigDecimal size, BigDecimal usableSize) {
        this.assetName = assetName;
        this.size = size;
        this.usableSize = usableSize;
    }

    public String getAssetName() { return assetName; }
    public BigDecimal getSize() { return size; }
    public BigDecimal getUsableSize() { return usableSize; }
}
