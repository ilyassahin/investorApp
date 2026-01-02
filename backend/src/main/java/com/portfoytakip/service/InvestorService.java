package com.portfoytakip.service;

import com.portfoytakip.dto.InvestorDTO;
import com.portfoytakip.model.Investor;
import com.portfoytakip.repository.CashFlowRepository;
import com.portfoytakip.repository.InvestmentRepository;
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
public class InvestorService {

    private final InvestorRepository investorRepository;
    private final InvestmentRepository investmentRepository;
    private final CashFlowRepository cashFlowRepository;

    public List<InvestorDTO> getAllInvestors() {
        return investorRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public InvestorDTO getInvestorById(Long id) {
        Investor investor = investorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Yatırımcı bulunamadı: " + id));
        return toDTO(investor);
    }

    public InvestorDTO createInvestor(InvestorDTO dto) {
        Investor investor = Investor.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .initialCapital(dto.getInitialCapital() != null ? dto.getInitialCapital() : BigDecimal.ZERO)
                .notes(dto.getNotes())
                .build();

        Investor saved = investorRepository.save(investor);
        log.info("Yeni yatırımcı oluşturuldu: {}", saved.getName());
        return toDTO(saved);
    }

    public InvestorDTO updateInvestor(Long id, InvestorDTO dto) {
        Investor investor = investorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Yatırımcı bulunamadı: " + id));

        investor.setName(dto.getName());
        investor.setEmail(dto.getEmail());
        investor.setPhone(dto.getPhone());
        investor.setInitialCapital(dto.getInitialCapital());
        investor.setNotes(dto.getNotes());

        Investor saved = investorRepository.save(investor);
        log.info("Yatırımcı güncellendi: {}", saved.getName());
        return toDTO(saved);
    }

    public void deleteInvestor(Long id) {
        Investor investor = investorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Yatırımcı bulunamadı: " + id));

        investorRepository.delete(investor);
        log.info("Yatırımcı silindi: {}", investor.getName());
    }

    private InvestorDTO toDTO(Investor investor) {
        BigDecimal totalDeposits = cashFlowRepository.sumDepositsByInvestorId(investor.getId());
        BigDecimal totalWithdrawals = cashFlowRepository.sumWithdrawalsByInvestorId(investor.getId());
        BigDecimal totalCost = investmentRepository.calculateTotalCostByInvestorId(investor.getId());

        long activeCount = investmentRepository.findByInvestorIdAndIsActiveTrue(investor.getId()).size();

        return InvestorDTO.builder()
                .id(investor.getId())
                .name(investor.getName())
                .email(investor.getEmail())
                .phone(investor.getPhone())
                .initialCapital(investor.getInitialCapital())
                .notes(investor.getNotes())
                .totalDeposits(totalDeposits != null ? totalDeposits : BigDecimal.ZERO)
                .totalWithdrawals(totalWithdrawals != null ? totalWithdrawals : BigDecimal.ZERO)
                .netCashFlow(calculateNet(totalDeposits, totalWithdrawals))
                .totalInvestedAmount(totalCost != null ? totalCost : BigDecimal.ZERO)
                .activeInvestmentCount((int) activeCount)
                .build();
    }

    private BigDecimal calculateNet(BigDecimal deposits, BigDecimal withdrawals) {
        BigDecimal d = deposits != null ? deposits : BigDecimal.ZERO;
        BigDecimal w = withdrawals != null ? withdrawals : BigDecimal.ZERO;
        return d.subtract(w);
    }
}
