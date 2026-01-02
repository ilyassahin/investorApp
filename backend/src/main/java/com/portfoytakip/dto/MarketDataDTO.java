package com.portfoytakip.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketDataDTO {
    private Map<String, BigDecimal> currencies; // USD, EUR, GBP -> TRY rates
    private Map<String, BigDecimal> gold; // GRAM, ONS, CEYREK, YARIM, TAM
    private BigDecimal silverPrice;
    private Map<String, BigDecimal> stocks; // Symbol -> Price
    private LocalDateTime lastUpdated;
    private String source;
}
