package com.portfoytakip.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestorDTO {
    private Long id;

    @NotBlank(message = "İsim boş olamaz")
    @Size(max = 100, message = "İsim 100 karakterden uzun olamaz")
    private String name;

    @Size(max = 150)
    private String email;

    @Size(max = 20)
    private String phone;

    private BigDecimal initialCapital;
    private String notes;

    // Summary fields
    private BigDecimal totalDeposits;
    private BigDecimal totalWithdrawals;
    private BigDecimal netCashFlow;
    private BigDecimal totalInvestedAmount;
    private BigDecimal currentPortfolioValue;
    private BigDecimal totalReturn;
    private BigDecimal totalReturnPercentage;
    private Integer activeInvestmentCount;

    private List<InvestmentDTO> investments;
    private List<CashFlowDTO> cashFlows;
}
