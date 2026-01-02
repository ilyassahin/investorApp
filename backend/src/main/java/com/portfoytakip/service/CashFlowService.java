package com.portfoytakip.service;

import com.portfoytakip.dto.CashFlowDTO;
import com.portfoytakip.dto.CreateCashFlowRequest;
import com.portfoytakip.model.CashFlow;
import com.portfoytakip.model.Investor;
import com.portfoytakip.repository.CashFlowRepository;
import com.portfoytakip.repository.InvestorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CashFlowService {

    private final CashFlowRepository cashFlowRepository;
    private final InvestorRepository investorRepository;

    public List<CashFlowDTO> getCashFlowsByInvestorId(Long investorId) {
        return cashFlowRepository.findByInvestorIdOrderByTransactionDateDesc(investorId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public CashFlowDTO createCashFlow(CreateCashFlowRequest request) {
        Investor investor = investorRepository.findById(request.getInvestorId())
                .orElseThrow(() -> new EntityNotFoundException("Yatırımcı bulunamadı: " + request.getInvestorId()));

        CashFlow cashFlow = CashFlow.builder()
                .investor(investor)
                .amount(request.getAmount())
                .flowType(request.getFlowType())
                .transactionDate(request.getTransactionDate())
                .description(request.getDescription())
                .build();

        CashFlow saved = cashFlowRepository.save(cashFlow);
        log.info("Para hareketi eklendi: {} - {} TL ({})",
                investor.getName(), saved.getAmount(), saved.getFlowType());
        return toDTO(saved);
    }

    public void deleteCashFlow(Long id) {
        CashFlow cashFlow = cashFlowRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Para hareketi bulunamadı: " + id));

        cashFlowRepository.delete(cashFlow);
        log.info("Para hareketi silindi: {}", id);
    }

    public BigDecimal getTotalDeposits(Long investorId) {
        BigDecimal total = cashFlowRepository.sumDepositsByInvestorId(investorId);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalWithdrawals(Long investorId) {
        BigDecimal total = cashFlowRepository.sumWithdrawalsByInvestorId(investorId);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getNetCashFlow(Long investorId) {
        BigDecimal net = cashFlowRepository.calculateNetCashFlowByInvestorId(investorId);
        return net != null ? net : BigDecimal.ZERO;
    }

    private CashFlowDTO toDTO(CashFlow cashFlow) {
        return CashFlowDTO.builder()
                .id(cashFlow.getId())
                .investorId(cashFlow.getInvestor().getId())
                .investorName(cashFlow.getInvestor().getName())
                .amount(cashFlow.getAmount())
                .flowType(cashFlow.getFlowType())
                .transactionDate(cashFlow.getTransactionDate())
                .description(cashFlow.getDescription())
                .build();
    }
}
