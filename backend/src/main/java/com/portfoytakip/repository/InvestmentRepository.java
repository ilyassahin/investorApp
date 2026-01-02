package com.portfoytakip.repository;

import com.portfoytakip.model.AssetType;
import com.portfoytakip.model.Investment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {

    List<Investment> findByInvestorIdOrderByPurchaseDateDesc(Long investorId);

    List<Investment> findByInvestorIdAndIsActiveTrue(Long investorId);

    List<Investment> findByInvestorIdAndAssetType(Long investorId, AssetType assetType);

    List<Investment> findByAssetCode(String assetCode);

    @Query("SELECT DISTINCT i.assetCode FROM Investment i WHERE i.isActive = true")
    List<String> findAllActiveAssetCodes();

    @Query("SELECT i FROM Investment i WHERE i.isActive = true ORDER BY i.purchaseDate DESC")
    List<Investment> findAllActiveInvestments();

    @Query("SELECT SUM(i.purchasePrice * i.quantity) FROM Investment i WHERE i.investor.id = :investorId AND i.isActive = true")
    java.math.BigDecimal calculateTotalCostByInvestorId(Long investorId);
}
