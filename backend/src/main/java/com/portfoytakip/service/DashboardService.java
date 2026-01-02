package com.portfoytakip.service;

import com.portfoytakip.dto.DashboardDTO;
import com.portfoytakip.dto.InvestmentDTO;
import com.portfoytakip.model.AssetType;
import com.portfoytakip.model.Investor;
import com.portfoytakip.repository.InvestorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final InvestorRepository investorRepository;
    private final InvestmentService investmentService;
    private final CashFlowService cashFlowService;
    private final MarketDataService marketDataService;

    public DashboardDTO getDashboard(Long investorId) {
        Investor investor = investorRepository.findById(investorId)
                .orElseThrow(() -> new EntityNotFoundException("Yatırımcı bulunamadı: " + investorId));

        List<InvestmentDTO> activeInvestments = investmentService.getActiveInvestmentsByInvestorId(investorId);

        // Calculate totals
        BigDecimal totalDeposits = cashFlowService.getTotalDeposits(investorId);
        BigDecimal totalWithdrawals = cashFlowService.getTotalWithdrawals(investorId);
        BigDecimal netCashFlow = totalDeposits.subtract(totalWithdrawals);

        BigDecimal totalInvestedAmount = activeInvestments.stream()
                .map(InvestmentDTO::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal currentPortfolioValue = activeInvestments.stream()
                .map(InvestmentDTO::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal availableCash = netCashFlow.subtract(totalInvestedAmount);

        // Calculate returns
        BigDecimal totalNominalReturn = currentPortfolioValue.subtract(totalInvestedAmount);
        BigDecimal totalNominalReturnPercentage = BigDecimal.ZERO;
        if (totalInvestedAmount.compareTo(BigDecimal.ZERO) > 0) {
            totalNominalReturnPercentage = totalNominalReturn
                    .divide(totalInvestedAmount, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        // Calculate USD based total return
        BigDecimal totalUsdBasedReturn = activeInvestments.stream()
                .map(inv -> inv.getUsdBasedReturn() != null ? inv.getUsdBasedReturn() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Asset distribution
        Map<String, BigDecimal> assetDistribution = new HashMap<>();
        Map<String, BigDecimal> assetDistributionPercentage = new HashMap<>();

        for (AssetType type : AssetType.values()) {
            BigDecimal typeValue = activeInvestments.stream()
                    .filter(inv -> inv.getAssetType() == type)
                    .map(InvestmentDTO::getCurrentValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (typeValue.compareTo(BigDecimal.ZERO) > 0) {
                assetDistribution.put(type.name(), typeValue);
                if (currentPortfolioValue.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal percentage = typeValue
                            .divide(currentPortfolioValue, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
                    assetDistributionPercentage.put(type.name(), percentage);
                }
            }
        }

        // Top performers (sorted by return percentage)
        List<InvestmentDTO> topPerformers = activeInvestments.stream()
                .filter(inv -> inv.getNominalReturnPercentage() != null)
                .sorted((a, b) -> b.getNominalReturnPercentage().compareTo(a.getNominalReturnPercentage()))
                .limit(5)
                .collect(Collectors.toList());

        // Worst performers
        List<InvestmentDTO> worstPerformers = activeInvestments.stream()
                .filter(inv -> inv.getNominalReturnPercentage() != null)
                .sorted(Comparator.comparing(InvestmentDTO::getNominalReturnPercentage))
                .limit(5)
                .collect(Collectors.toList());

        // Recent investments
        List<InvestmentDTO> recentInvestments = activeInvestments.stream()
                .sorted((a, b) -> b.getPurchaseDate().compareTo(a.getPurchaseDate()))
                .limit(5)
                .collect(Collectors.toList());

        return DashboardDTO.builder()
                .investorId(investorId)
                .investorName(investor.getName())
                .totalDeposits(totalDeposits)
                .totalWithdrawals(totalWithdrawals)
                .netCashFlow(netCashFlow)
                .totalInvestedAmount(totalInvestedAmount)
                .currentPortfolioValue(currentPortfolioValue)
                .availableCash(availableCash)
                .totalNominalReturn(totalNominalReturn)
                .totalNominalReturnPercentage(totalNominalReturnPercentage)
                .totalUsdBasedReturn(totalUsdBasedReturn)
                .assetDistribution(assetDistribution)
                .assetDistributionPercentage(assetDistributionPercentage)
                .topPerformers(topPerformers)
                .worstPerformers(worstPerformers)
                .recentInvestments(recentInvestments)
                .usdTryRate(marketDataService.getCurrentUsdTryRate())
                .eurTryRate(marketDataService.getCurrentEurTryRate())
                .goldPrice(marketDataService.getCurrentGoldPrice())
                .silverPrice(marketDataService.getCurrentSilverPrice())
                .build();
    }

    public DashboardDTO getOverallDashboard() {
        List<Investor> investors = investorRepository.findAll();

        BigDecimal totalDeposits = BigDecimal.ZERO;
        BigDecimal totalWithdrawals = BigDecimal.ZERO;
        BigDecimal totalInvestedAmount = BigDecimal.ZERO;
        BigDecimal currentPortfolioValue = BigDecimal.ZERO;

        Map<String, BigDecimal> assetDistribution = new HashMap<>();
        List<InvestmentDTO> allInvestments = new ArrayList<>();

        for (Investor investor : investors) {
            totalDeposits = totalDeposits.add(cashFlowService.getTotalDeposits(investor.getId()));
            totalWithdrawals = totalWithdrawals.add(cashFlowService.getTotalWithdrawals(investor.getId()));

            List<InvestmentDTO> investments = investmentService.getActiveInvestmentsByInvestorId(investor.getId());
            allInvestments.addAll(investments);

            for (InvestmentDTO inv : investments) {
                totalInvestedAmount = totalInvestedAmount.add(inv.getTotalCost());
                currentPortfolioValue = currentPortfolioValue.add(inv.getCurrentValue());

                String typeKey = inv.getAssetType().name();
                assetDistribution.merge(typeKey, inv.getCurrentValue(), BigDecimal::add);
            }
        }

        BigDecimal netCashFlow = totalDeposits.subtract(totalWithdrawals);
        BigDecimal availableCash = netCashFlow.subtract(totalInvestedAmount);
        BigDecimal totalNominalReturn = currentPortfolioValue.subtract(totalInvestedAmount);

        BigDecimal totalNominalReturnPercentage = BigDecimal.ZERO;
        if (totalInvestedAmount.compareTo(BigDecimal.ZERO) > 0) {
            totalNominalReturnPercentage = totalNominalReturn
                    .divide(totalInvestedAmount, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        // Top performers across all investors
        List<InvestmentDTO> topPerformers = allInvestments.stream()
                .filter(inv -> inv.getNominalReturnPercentage() != null)
                .sorted((a, b) -> b.getNominalReturnPercentage().compareTo(a.getNominalReturnPercentage()))
                .limit(5)
                .collect(Collectors.toList());

        return DashboardDTO.builder()
                .investorName("Tüm Portföy")
                .totalDeposits(totalDeposits)
                .totalWithdrawals(totalWithdrawals)
                .netCashFlow(netCashFlow)
                .totalInvestedAmount(totalInvestedAmount)
                .currentPortfolioValue(currentPortfolioValue)
                .availableCash(availableCash)
                .totalNominalReturn(totalNominalReturn)
                .totalNominalReturnPercentage(totalNominalReturnPercentage)
                .assetDistribution(assetDistribution)
                .topPerformers(topPerformers)
                .usdTryRate(marketDataService.getCurrentUsdTryRate())
                .eurTryRate(marketDataService.getCurrentEurTryRate())
                .goldPrice(marketDataService.getCurrentGoldPrice())
                .silverPrice(marketDataService.getCurrentSilverPrice())
                .build();
    }
}
