package com.example.brokerage.controller;

import com.example.brokerage.dto.AssetResponse;
import com.example.brokerage.model.Asset;
import com.example.brokerage.repository.AssetRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/assets")
public class AssetController {

    private final AssetRepository assetRepo;

    public AssetController(AssetRepository assetRepo) {
        this.assetRepo = assetRepo;
    }

    @GetMapping
    public ResponseEntity<?> listAssets(
            @RequestParam(required = false) String customerId,
            Authentication auth,
            HttpServletRequest req
    ) {
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        String effectiveCustomerId = (String) req.getAttribute("customerId");
        if (isAdmin && customerId != null) {
            effectiveCustomerId = customerId;
        }

        List<Asset> assets = assetRepo.findByCustomerId(effectiveCustomerId);
        List<AssetResponse> resp = assets.stream()
                .map(a -> new AssetResponse(a.getAssetName(), a.getSize(), a.getUsableSize()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    @PostMapping
    public ResponseEntity<?> upsertAsset(
            @RequestParam String assetName,
            @RequestParam String customerId,
            @RequestParam(required = false, defaultValue = "0") BigDecimal size,
            @RequestParam(required = false, defaultValue = "0") BigDecimal usableSize,
            Authentication auth,
            HttpServletRequest req
    ) {
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String effectiveCustomerId = (String) req.getAttribute("customerId");
        if (isAdmin) {
            effectiveCustomerId = customerId;
        }

        Asset asset = assetRepo.findByCustomerIdAndAssetName(effectiveCustomerId, assetName)
                .orElse(new Asset(effectiveCustomerId, assetName, BigDecimal.ZERO, BigDecimal.ZERO));
        if (size.compareTo(BigDecimal.ZERO) > 0) asset.setSize(size);
        if (usableSize.compareTo(BigDecimal.ZERO) > 0) asset.setUsableSize(usableSize);
        assetRepo.save(asset);
        return ResponseEntity.ok("ok");
    }
}
