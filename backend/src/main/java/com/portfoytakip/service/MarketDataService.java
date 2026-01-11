package com.portfoytakip.service;

import com.portfoytakip.dto.MarketDataDTO;
import com.portfoytakip.model.AssetType;
import com.portfoytakip.model.PriceHistory;
import com.portfoytakip.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarketDataService {

    private final PriceHistoryRepository priceHistoryRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    // In-memory cache for faster access
    private final Map<String, BigDecimal> priceCache = new ConcurrentHashMap<>();
    private LocalDateTime lastUpdate = null;

    // Fallback/default prices (can be updated manually)
    private static final Map<String, BigDecimal> DEFAULT_PRICES = new HashMap<>() {
        {
            // Currencies (approximate 2026 values)
            put("USD", new BigDecimal("43.00"));
            put("EUR", new BigDecimal("50.00"));
            put("GBP", new BigDecimal("57.50"));

            // Gold prices (TRY) - approximate 2026 values
            put("XAU", new BigDecimal("3500")); // Gram altın
            put("GOLD_GRAM", new BigDecimal("3500"));
            put("GOLD_ONS", new BigDecimal("108000"));
            put("GOLD_CEYREK", new BigDecimal("5700"));
            put("GOLD_YARIM", new BigDecimal("11400"));
            put("GOLD_TAM", new BigDecimal("22800"));

            // Silver (TRY per gram)
            put("XAG", new BigDecimal("42"));
            put("SILVER_GRAM", new BigDecimal("42"));

            // Some popular BIST stocks (example prices)
            put("THYAO", new BigDecimal("290"));
            put("GARAN", new BigDecimal("115"));
            put("AKBNK", new BigDecimal("58"));
            put("EREGL", new BigDecimal("52"));
            put("KCHOL", new BigDecimal("185"));
            put("SISE", new BigDecimal("48"));
            put("TUPRS", new BigDecimal("165"));
            put("SAHOL", new BigDecimal("78"));
            put("BIMAS", new BigDecimal("580"));
            put("ASELS", new BigDecimal("55"));
        }
    };

    public BigDecimal getCurrentPrice(String assetCode, AssetType assetType) {
        String key = assetCode.toUpperCase();

        // Check cache first
        if (priceCache.containsKey(key)) {
            return priceCache.get(key);
        }

        // Check database
        return priceHistoryRepository.findTopByAssetCodeOrderByRecordedAtDesc(key)
                .map(PriceHistory::getPrice)
                .orElseGet(() -> DEFAULT_PRICES.getOrDefault(key, BigDecimal.ONE));
    }

    public BigDecimal getCurrentUsdTryRate() {
        return getCurrentPrice("USD", AssetType.CURRENCY);
    }

    public BigDecimal getCurrentEurTryRate() {
        return getCurrentPrice("EUR", AssetType.CURRENCY);
    }

    public BigDecimal getCurrentGoldPrice() {
        return getCurrentPrice("XAU", AssetType.GOLD);
    }

    public BigDecimal getCurrentSilverPrice() {
        return getCurrentPrice("XAG", AssetType.SILVER);
    }

    public MarketDataDTO getAllMarketData() {
        Map<String, BigDecimal> currencies = new HashMap<>();
        currencies.put("USD", getCurrentPrice("USD", AssetType.CURRENCY));
        currencies.put("EUR", getCurrentPrice("EUR", AssetType.CURRENCY));
        currencies.put("GBP", getCurrentPrice("GBP", AssetType.CURRENCY));

        Map<String, BigDecimal> gold = new HashMap<>();
        gold.put("GRAM", getCurrentPrice("GOLD_GRAM", AssetType.GOLD));
        gold.put("ONS", getCurrentPrice("GOLD_ONS", AssetType.GOLD));
        gold.put("CEYREK", getCurrentPrice("GOLD_CEYREK", AssetType.GOLD));
        gold.put("YARIM", getCurrentPrice("GOLD_YARIM", AssetType.GOLD));
        gold.put("TAM", getCurrentPrice("GOLD_TAM", AssetType.GOLD));

        return MarketDataDTO.builder()
                .currencies(currencies)
                .gold(gold)
                .silverPrice(getCurrentPrice("XAG", AssetType.SILVER))
                .lastUpdated(lastUpdate != null ? lastUpdate : LocalDateTime.now())
                .source("cache/default")
                .build();
    }

    public void updatePrice(String assetCode, AssetType assetType, BigDecimal price) {
        String key = assetCode.toUpperCase();

        // Update cache
        priceCache.put(key, price);

        // Save to database
        PriceHistory history = PriceHistory.builder()
                .assetCode(key)
                .assetType(assetType)
                .price(price)
                .currency("TRY")
                .build();
        priceHistoryRepository.save(history);

        lastUpdate = LocalDateTime.now();
        log.info("Fiyat güncellendi: {} = {} TRY", key, price);
    }

    public void updatePrices(Map<String, BigDecimal> prices, AssetType assetType) {
        prices.forEach((code, price) -> updatePrice(code, assetType, price));
    }

    @Scheduled(fixedRate = 900000) // Every 15 minutes
    public void refreshMarketData() {
        log.info("Piyasa verileri güncelleniyor...");
        try {
            fetchCurrencyRates();
            fetchGoldPrices();
        } catch (Exception e) {
            log.warn("Piyasa verileri güncellenemedi: {}", e.getMessage());
        }
    }

    private void fetchCurrencyRates() {
        try {
            // Using TCMB (Turkish Central Bank) official API
            String url = "https://www.tcmb.gov.tr/kurlar/today.xml";
            String xmlResponse = restTemplate.getForObject(url, String.class);

            if (xmlResponse != null) {
                parseTcmbXml(xmlResponse);
            }

        } catch (Exception e) {
            log.error("Döviz kurları çekilemedi: {}", e.getMessage());
        }
    }

    private void parseTcmbXml(String xml) {
        try {
            // Parse USD
            String usdPattern = "<Currency[^>]*Kod=\"USD\"[^>]*>.*?<ForexSelling>([0-9.]+)</ForexSelling>.*?</Currency>";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(usdPattern,
                    java.util.regex.Pattern.DOTALL);
            java.util.regex.Matcher matcher = pattern.matcher(xml);

            if (matcher.find()) {
                BigDecimal usdTry = new BigDecimal(matcher.group(1));
                updatePrice("USD", AssetType.CURRENCY, usdTry);
                log.info("USD/TRY kuru güncellendi: {}", usdTry);
            }

            // Parse EUR
            String eurPattern = "<Currency[^>]*Kod=\"EUR\"[^>]*>.*?<ForexSelling>([0-9.]+)</ForexSelling>.*?</Currency>";
            pattern = java.util.regex.Pattern.compile(eurPattern, java.util.regex.Pattern.DOTALL);
            matcher = pattern.matcher(xml);

            if (matcher.find()) {
                BigDecimal eurTry = new BigDecimal(matcher.group(1));
                updatePrice("EUR", AssetType.CURRENCY, eurTry);
                log.info("EUR/TRY kuru güncellendi: {}", eurTry);
            }

            // Parse GBP
            String gbpPattern = "<Currency[^>]*Kod=\"GBP\"[^>]*>.*?<ForexSelling>([0-9.]+)</ForexSelling>.*?</Currency>";
            pattern = java.util.regex.Pattern.compile(gbpPattern, java.util.regex.Pattern.DOTALL);
            matcher = pattern.matcher(xml);

            if (matcher.find()) {
                BigDecimal gbpTry = new BigDecimal(matcher.group(1));
                updatePrice("GBP", AssetType.CURRENCY, gbpTry);
                log.info("GBP/TRY kuru güncellendi: {}", gbpTry);
            }

        } catch (Exception e) {
            log.error("TCMB XML parse hatası: {}", e.getMessage());
        }
    }

    private void fetchGoldPrices() {
        try {
            // Using a public Turkish gold price API
            String url = "https://finans.truncgil.com/v4/today.json";
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response != null) {
                // Gram altın (GRA key in API)
                if (response.containsKey("GRA")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> gramAltin = (Map<String, Object>) response.get("GRA");
                    if (gramAltin.containsKey("Selling")) {
                        BigDecimal price = new BigDecimal(gramAltin.get("Selling").toString());
                        updatePrice("GOLD_GRAM", AssetType.GOLD, price);
                        updatePrice("XAU", AssetType.GOLD, price);
                        log.info("Gram altın fiyatı güncellendi: {} TRY", price);
                    }
                }

                // Çeyrek altın
                if (response.containsKey("CEYREKALTIN")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> ceyrekAltin = (Map<String, Object>) response.get("CEYREKALTIN");
                    if (ceyrekAltin.containsKey("Selling")) {
                        BigDecimal price = new BigDecimal(ceyrekAltin.get("Selling").toString());
                        updatePrice("GOLD_CEYREK", AssetType.GOLD, price);
                        log.info("Çeyrek altın fiyatı güncellendi: {} TRY", price);
                    }
                }

                // Yarım altın
                if (response.containsKey("YARIMALTIN")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> yarimAltin = (Map<String, Object>) response.get("YARIMALTIN");
                    if (yarimAltin.containsKey("Selling")) {
                        BigDecimal price = new BigDecimal(yarimAltin.get("Selling").toString());
                        updatePrice("GOLD_YARIM", AssetType.GOLD, price);
                        log.info("Yarım altın fiyatı güncellendi: {} TRY", price);
                    }
                }

                // Tam altın
                if (response.containsKey("TAMALTIN")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> tamAltin = (Map<String, Object>) response.get("TAMALTIN");
                    if (tamAltin.containsKey("Selling")) {
                        BigDecimal price = new BigDecimal(tamAltin.get("Selling").toString());
                        updatePrice("GOLD_TAM", AssetType.GOLD, price);
                        log.info("Tam altın fiyatı güncellendi: {} TRY", price);
                    }
                }

                // Gümüş
                if (response.containsKey("GUMUS")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> gumus = (Map<String, Object>) response.get("GUMUS");
                    if (gumus.containsKey("Selling")) {
                        BigDecimal price = new BigDecimal(gumus.get("Selling").toString());
                        updatePrice("XAG", AssetType.SILVER, price);
                        updatePrice("SILVER_GRAM", AssetType.SILVER, price);
                        log.info("Gümüş fiyatı güncellendi: {} TRY", price);
                    }
                }
            }

        } catch (Exception e) {
            log.error("Altın fiyatları çekilemedi: {}", e.getMessage());
        }
    }

    // Manual price update endpoints (for testing or manual entry)
    public void setManualPrice(String assetCode, BigDecimal price, AssetType assetType) {
        updatePrice(assetCode, assetType, price);
    }

    public void initializeDefaultPrices() {
        log.info("Varsayılan fiyatlar yükleniyor...");
        priceCache.putAll(DEFAULT_PRICES);
        lastUpdate = LocalDateTime.now();
    }
}
