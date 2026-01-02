package com.portfoytakip.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "investments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investor_id", nullable = false)
    private Investor investor;

    @NotNull(message = "Varlık türü boş olamaz")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssetType assetType;

    @NotNull(message = "Varlık kodu boş olamaz")
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String assetCode;

    @Size(max = 100)
    @Column(length = 100)
    private String assetName;

    @NotNull(message = "Miktar boş olamaz")
    @Positive(message = "Miktar pozitif olmalı")
    @Column(nullable = false, precision = 15, scale = 6)
    private BigDecimal quantity;

    @NotNull(message = "Alış fiyatı boş olamaz")
    @Positive(message = "Alış fiyatı pozitif olmalı")
    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal purchasePrice;

    @Size(max = 3)
    @Column(length = 3)
    @Builder.Default
    private String purchasePriceCurrency = "TRY";

    @Column(precision = 15, scale = 4)
    private BigDecimal purchaseExchangeRate; // Alış tarihindeki USD/TRY kuru

    @NotNull(message = "Alış tarihi boş olamaz")
    @Column(nullable = false)
    private LocalDate purchaseDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Builder.Default
    private Boolean isActive = true;

    @Column(precision = 15, scale = 4)
    private BigDecimal soldPrice;

    private LocalDate soldDate;

    @Column(precision = 15, scale = 4)
    private BigDecimal soldExchangeRate; // Satış tarihindeki USD/TRY kuru

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Calculate total cost
    public BigDecimal getTotalCost() {
        return purchasePrice.multiply(quantity);
    }
}
