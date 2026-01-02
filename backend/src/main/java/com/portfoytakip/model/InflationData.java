package com.portfoytakip.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inflation_data", indexes = {
    @Index(name = "idx_inflation_year_month", columnList = "yearMonth", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InflationData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 7, unique = true)
    private String yearMonth; // Format: 2024-01

    @Column(precision = 6, scale = 2)
    private BigDecimal monthlyRate;

    @Column(precision = 6, scale = 2)
    private BigDecimal yearlyRate;

    @Column(precision = 10, scale = 2)
    private BigDecimal tufeIndex;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
