package com.portfoytakip.dto;

import com.portfoytakip.model.AssetType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateInvestmentRequest {

    @NotNull(message = "Yatırımcı ID boş olamaz")
    private Long investorId;

    @NotNull(message = "Varlık türü boş olamaz")
    private AssetType assetType;

    @NotNull(message = "Varlık kodu boş olamaz")
    @Size(max = 20, message = "Varlık kodu 20 karakterden uzun olamaz")
    private String assetCode;

    @Size(max = 100)
    private String assetName;

    @NotNull(message = "Miktar boş olamaz")
    @Positive(message = "Miktar pozitif olmalı")
    private BigDecimal quantity;

    @NotNull(message = "Alış fiyatı boş olamaz")
    @Positive(message = "Alış fiyatı pozitif olmalı")
    private BigDecimal purchasePrice;

    @Builder.Default
    private String purchasePriceCurrency = "TRY";

    @NotNull(message = "Alış tarihi boş olamaz")
    private LocalDate purchaseDate;

    private String notes;
}
