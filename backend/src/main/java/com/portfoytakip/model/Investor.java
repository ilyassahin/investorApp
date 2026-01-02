package com.portfoytakip.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "investors")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Investor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "İsim boş olamaz")
    @Size(max = 100, message = "İsim 100 karakterden uzun olamaz")
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 150)
    @Column(length = 150)
    private String email;

    @Size(max = 20)
    @Column(length = 20)
    private String phone;

    @Column(precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal initialCapital = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "investor", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Investment> investments = new ArrayList<>();

    @OneToMany(mappedBy = "investor", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CashFlow> cashFlows = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Helper methods
    public void addInvestment(Investment investment) {
        investments.add(investment);
        investment.setInvestor(this);
    }

    public void removeInvestment(Investment investment) {
        investments.remove(investment);
        investment.setInvestor(null);
    }

    public void addCashFlow(CashFlow cashFlow) {
        cashFlows.add(cashFlow);
        cashFlow.setInvestor(this);
    }

    public void removeCashFlow(CashFlow cashFlow) {
        cashFlows.remove(cashFlow);
        cashFlow.setInvestor(null);
    }
}
