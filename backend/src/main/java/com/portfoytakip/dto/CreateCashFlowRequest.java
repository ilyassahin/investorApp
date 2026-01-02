package com.portfoytakip.dto;

import com.portfoytakip.model.FlowType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCashFlowRequest {

    @NotNull(message = "Yatırımcı ID boş olamaz")
    private Long investorId;

    @NotNull(message = "Tutar boş olamaz")
    @Positive(message = "Tutar pozitif olmalı")
    private BigDecimal amount;

    @NotNull(message = "Hareket türü boş olamaz")
    private FlowType flowType;

    @NotNull(message = "İşlem tarihi boş olamaz")
    private LocalDate transactionDate;

    private String description;
}
