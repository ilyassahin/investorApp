package com.portfoytakip.service;

import com.portfoytakip.dto.CreateInvestmentRequest;
import com.portfoytakip.dto.InvestmentDTO;
import com.portfoytakip.model.Investment;
import com.portfoytakip.model.Investor;
import com.portfoytakip.repository.InvestmentRepository;
import com.portfoytakip.repository.InvestorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvestmentService {

    private final InvestmentRepository investmentRepository;
    private final InvestorRepository investorRepository;
    private final MarketDataService marketDataService;

    public List<InvestmentDTO> getInvestmentsByInvestorId(Long investorId) {
        return investmentRepository.findByInvestorIdOrderByPurchaseDateDesc(investorId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<InvestmentDTO> getActiveInvestmentsByInvestorId(Long investorId) {
        return investmentRepository.findByInvestorIdAndIsActiveTrue(investorId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public InvestmentDTO getInvestmentById(Long id) {
        Investment investment = investmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Yatırım bulunamadı: " + id));
        return toDTO(investment);
    }

    public InvestmentDTO createInvestment(CreateInvestmentRequest request) {
        Investor investor = investorRepository.findById(request.getInvestorId())
                .orElseThrow(() -> new EntityNotFoundException("Yatırımcı bulunamadı: " + request.getInvestorId()));

        // Get current exchange rate for reference
        BigDecimal currentUsdRate = marketDataService.getCurrentUsdTryRate();

        Investment investment = Investment.builder()
                .investor(investor)
                .assetType(request.getAssetType())
                .assetCode(request.getAssetCode().toUpperCase())
                .assetName(request.getAssetName())
                .quantity(request.getQuantity())
                .purchasePrice(request.getPurchasePrice())
                .purchasePriceCurrency(request.getPurchasePriceCurrency())
                .purchaseExchangeRate(currentUsdRate)
                .purchaseDate(request.getPurchaseDate())
                .notes(request.getNotes())
                .isActive(true)
                .build();

        Investment saved = investmentRepository.save(investment);
        log.info("Yeni yatırım eklendi: {} - {} x {} @ {}",
                investor.getName(), saved.getAssetCode(), saved.getQuantity(), saved.getPurchasePrice());
        return toDTO(saved);
    }

    public InvestmentDTO updateInvestment(Long id, CreateInvestmentRequest request) {
        Investment investment = investmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Yatırım bulunamadı: " + id));

        investment.setAssetType(request.getAssetType());
        investment.setAssetCode(request.getAssetCode().toUpperCase());
        investment.setAssetName(request.getAssetName());
        investment.setQuantity(request.getQuantity());
        investment.setPurchasePrice(request.getPurchasePrice());
        investment.setPurchasePriceCurrency(request.getPurchasePriceCurrency());
        investment.setPurchaseDate(request.getPurchaseDate());
        investment.setNotes(request.getNotes());

        Investment saved = investmentRepository.save(investment);
        log.info("Yatırım güncellendi: {}", id);
        return toDTO(saved);
    }

    public InvestmentDTO sellInvestment(Long id, BigDecimal soldPrice, LocalDate soldDate) {
        Investment investment = investmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Yatırım bulunamadı: " + id));

        BigDecimal currentUsdRate = marketDataService.getCurrentUsdTryRate();

        investment.setIsActive(false);
        investment.setSoldPrice(soldPrice);
        investment.setSoldDate(soldDate);
        investment.setSoldExchangeRate(currentUsdRate);

        Investment saved = investmentRepository.save(investment);
        log.info("Yatırım satıldı: {} @ {}", id, soldPrice);
        return toDTO(saved);
    }

    public void deleteInvestment(Long id) {
        Investment investment = investmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Yatırım bulunamadı: " + id));

        investmentRepository.delete(investment);
        log.info("Yatırım silindi: {}", id);
    }

    public List<InvestmentDTO> getAllActiveInvestments() {
        return investmentRepository.findAllActiveInvestments()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private InvestmentDTO toDTO(Investment investment) {
        BigDecimal currentPrice = marketDataService.getCurrentPrice(
                investment.getAssetCode(),
                investment.getAssetType());

        BigDecimal currentUsdRate = marketDataService.getCurrentUsdTryRate();

        // Calculate values
        BigDecimal totalCost = investment.getPurchasePrice().multiply(investment.getQuantity());
        BigDecimal currentValue = currentPrice.multiply(investment.getQuantity());
        BigDecimal nominalReturn = currentValue.subtract(totalCost);

        BigDecimal nominalReturnPercentage = BigDecimal.ZERO;
        if (totalCost.compareTo(BigDecimal.ZERO) > 0) {
            nominalReturnPercentage = nominalReturn
                    .divide(totalCost, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        // Calculate holding days
        long holdingDays = ChronoUnit.DAYS.between(investment.getPurchaseDate(), LocalDate.now());

        // Calculate annualized return (CAGR)
        BigDecimal annualizedReturn = BigDecimal.ZERO;
        if (holdingDays > 0 && totalCost.compareTo(BigDecimal.ZERO) > 0) {
            double ratio = currentValue.doubleValue() / totalCost.doubleValue();
            double years = holdingDays / 365.0;
            if (ratio > 0 && years > 0) {
                double cagr = (Math.pow(ratio, 1.0 / years) - 1) * 100;
                annualizedReturn = BigDecimal.valueOf(cagr).setScale(2, RoundingMode.HALF_UP);
            }
        }

        // Calculate USD based return
        BigDecimal usdBasedReturn = BigDecimal.ZERO;
        BigDecimal usdBasedReturnPercentage = BigDecimal.ZERO;
        if (investment.getPurchaseExchangeRate() != null &&
                investment.getPurchaseExchangeRate().compareTo(BigDecimal.ZERO) > 0 &&
                currentUsdRate.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal purchaseCostInUsd = totalCost.divide(investment.getPurchaseExchangeRate(), 4,
                    RoundingMode.HALF_UP);
            BigDecimal currentValueInUsd = currentValue.divide(currentUsdRate, 4, RoundingMode.HALF_UP);
            usdBasedReturn = currentValueInUsd.subtract(purchaseCostInUsd);

            if (purchaseCostInUsd.compareTo(BigDecimal.ZERO) > 0) {
                usdBasedReturnPercentage = usdBasedReturn
                        .divide(purchaseCostInUsd, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
            }
        }

        return InvestmentDTO.builder()
                .id(investment.getId())
                .investorId(investment.getInvestor().getId())
                .investorName(investment.getInvestor().getName())
                .assetType(investment.getAssetType())
                .assetCode(investment.getAssetCode())
                .assetName(investment.getAssetName())
                .quantity(investment.getQuantity())
                .purchasePrice(investment.getPurchasePrice())
                .purchasePriceCurrency(investment.getPurchasePriceCurrency())
                .purchaseExchangeRate(investment.getPurchaseExchangeRate())
                .purchaseDate(investment.getPurchaseDate())
                .notes(investment.getNotes())
                .isActive(investment.getIsActive())
                .soldPrice(investment.getSoldPrice())
                .soldDate(investment.getSoldDate())
                .totalCost(totalCost)
                .currentPrice(currentPrice)
                .currentValue(currentValue)
                .nominalReturn(nominalReturn)
                .nominalReturnPercentage(nominalReturnPercentage)
                .usdBasedReturn(usdBasedReturn)
                .usdBasedReturnPercentage(usdBasedReturnPercentage)
                .annualizedReturn(annualizedReturn)
                .holdingDays((int) holdingDays)
                .build();
    }
}
