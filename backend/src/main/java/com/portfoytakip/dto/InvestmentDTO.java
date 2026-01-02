package com.portfoytakip.dto;

import com.portfoytakip.model.AssetType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentDTO {
    private Long id;
    private Long investorId;
    private String investorName;
    private AssetType assetType;
    private String assetCode;
    private String assetName;
    private BigDecimal quantity;
    private BigDecimal purchasePrice;
    private String purchasePriceCurrency;
    private BigDecimal purchaseExchangeRate;
    private LocalDate purchaseDate;
    private String notes;
    private Boolean isActive;
    private BigDecimal soldPrice;
    private LocalDate soldDate;

    // Calculated fields
    private BigDecimal totalCost;
    private BigDecimal currentPrice;
    private BigDecimal currentValue;
    private BigDecimal nominalReturn;
    private BigDecimal nominalReturnPercentage;
    private BigDecimal realReturn;
    private BigDecimal realReturnPercentage;
    private BigDecimal usdBasedReturn;
    private BigDecimal usdBasedReturnPercentage;
    private BigDecimal annualizedReturn;
    private Integer holdingDays;
}
