package com.portfoytakip.controller;

import com.portfoytakip.dto.DashboardDTO;
import com.portfoytakip.dto.MarketDataDTO;
import com.portfoytakip.model.AssetType;
import com.portfoytakip.service.DashboardService;
import com.portfoytakip.service.MarketDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
@Tag(name = "Market Data", description = "Piyasa verileri API'leri")
@CrossOrigin
public class MarketDataController {

    private final MarketDataService marketDataService;
    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Tüm piyasa verilerini getir")
    public ResponseEntity<MarketDataDTO> getAllMarketData() {
        return ResponseEntity.ok(marketDataService.getAllMarketData());
    }

    @GetMapping("/currencies")
    @Operation(summary = "Döviz kurlarını getir")
    public ResponseEntity<Map<String, BigDecimal>> getCurrencyRates() {
        Map<String, BigDecimal> currencies = Map.of(
                "USD", marketDataService.getCurrentUsdTryRate(),
                "EUR", marketDataService.getCurrentEurTryRate());
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/gold")
    @Operation(summary = "Altın fiyatını getir")
    public ResponseEntity<BigDecimal> getGoldPrice() {
        return ResponseEntity.ok(marketDataService.getCurrentGoldPrice());
    }

    @GetMapping("/silver")
    @Operation(summary = "Gümüş fiyatını getir")
    public ResponseEntity<BigDecimal> getSilverPrice() {
        return ResponseEntity.ok(marketDataService.getCurrentSilverPrice());
    }

    @GetMapping("/price/{assetCode}")
    @Operation(summary = "Belirli bir varlığın fiyatını getir")
    public ResponseEntity<BigDecimal> getAssetPrice(
            @PathVariable String assetCode,
            @RequestParam(defaultValue = "STOCK") AssetType assetType) {
        return ResponseEntity.ok(marketDataService.getCurrentPrice(assetCode, assetType));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Piyasa verilerini yenile")
    public ResponseEntity<String> refreshMarketData() {
        marketDataService.refreshMarketData();
        return ResponseEntity.ok("Piyasa verileri güncellendi");
    }

    @PostMapping("/price")
    @Operation(summary = "Manuel fiyat güncelle")
    public ResponseEntity<String> updatePrice(@RequestBody Map<String, Object> request) {
        String assetCode = (String) request.get("assetCode");
        BigDecimal price = new BigDecimal(request.get("price").toString());
        AssetType assetType = AssetType.valueOf((String) request.getOrDefault("assetType", "STOCK"));

        marketDataService.setManualPrice(assetCode, price, assetType);
        return ResponseEntity.ok("Fiyat güncellendi: " + assetCode + " = " + price + " TRY");
    }

    @GetMapping("/dashboard/overall")
    @Operation(summary = "Genel portföy dashboard'u")
    public ResponseEntity<DashboardDTO> getOverallDashboard() {
        return ResponseEntity.ok(dashboardService.getOverallDashboard());
    }
}
