package com.portfoytakip.dto;

import com.portfoytakip.model.FlowType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashFlowDTO {
    private Long id;
    private Long investorId;
    private String investorName;
    private BigDecimal amount;
    private FlowType flowType;
    private LocalDate transactionDate;
    private String description;
}
