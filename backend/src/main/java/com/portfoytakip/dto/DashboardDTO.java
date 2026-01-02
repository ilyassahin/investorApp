package com.portfoytakip.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {
    private Long investorId;
    private String investorName;

    // Summary
    private BigDecimal totalDeposits;
    private BigDecimal totalWithdrawals;
    private BigDecimal netCashFlow;
    private BigDecimal totalInvestedAmount;
    private BigDecimal currentPortfolioValue;
    private BigDecimal availableCash;

    // Returns
    private BigDecimal totalNominalReturn;
    private BigDecimal totalNominalReturnPercentage;
    private BigDecimal totalRealReturn;
    private BigDecimal totalRealReturnPercentage;
    private BigDecimal totalUsdBasedReturn;
    private BigDecimal totalUsdBasedReturnPercentage;

    // Asset distribution
    private Map<String, BigDecimal> assetDistribution; // AssetType -> Value
    private Map<String, BigDecimal> assetDistributionPercentage;

    // Recent activity
    private List<InvestmentDTO> topPerformers;
    private List<InvestmentDTO> worstPerformers;
    private List<InvestmentDTO> recentInvestments;

    // Market rates (for display)
    private BigDecimal usdTryRate;
    private BigDecimal eurTryRate;
    private BigDecimal goldPrice;
    private BigDecimal silverPrice;
}
