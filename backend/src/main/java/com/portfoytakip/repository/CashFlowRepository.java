package com.portfoytakip.repository;

import com.portfoytakip.model.CashFlow;
import com.portfoytakip.model.FlowType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CashFlowRepository extends JpaRepository<CashFlow, Long> {

    List<CashFlow> findByInvestorIdOrderByTransactionDateDesc(Long investorId);

    List<CashFlow> findByInvestorIdAndFlowType(Long investorId, FlowType flowType);

    List<CashFlow> findByInvestorIdAndTransactionDateBetween(Long investorId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(c.amount) FROM CashFlow c WHERE c.investor.id = :investorId AND c.flowType = 'DEPOSIT'")
    BigDecimal sumDepositsByInvestorId(Long investorId);

    @Query("SELECT SUM(c.amount) FROM CashFlow c WHERE c.investor.id = :investorId AND c.flowType = 'WITHDRAWAL'")
    BigDecimal sumWithdrawalsByInvestorId(Long investorId);

    @Query("SELECT SUM(CASE WHEN c.flowType = 'DEPOSIT' THEN c.amount ELSE -c.amount END) FROM CashFlow c WHERE c.investor.id = :investorId")
    BigDecimal calculateNetCashFlowByInvestorId(Long investorId);
}
