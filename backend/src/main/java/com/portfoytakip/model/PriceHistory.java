package com.portfoytakip.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_history", indexes = {
    @Index(name = "idx_price_history_asset", columnList = "assetCode, assetType"),
    @Index(name = "idx_price_history_recorded", columnList = "recordedAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String assetCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssetType assetType;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal price;

    @Column(length = 3)
    @Builder.Default
    private String currency = "TRY";

    @CreationTimestamp
    private LocalDateTime recordedAt;
}
