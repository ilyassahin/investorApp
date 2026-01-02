package com.portfoytakip.repository;

import com.portfoytakip.model.AssetType;
import com.portfoytakip.model.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    Optional<PriceHistory> findTopByAssetCodeOrderByRecordedAtDesc(String assetCode);

    List<PriceHistory> findByAssetCodeOrderByRecordedAtDesc(String assetCode);

    @Query("SELECT p FROM PriceHistory p WHERE p.assetCode = :assetCode AND p.recordedAt >= :since ORDER BY p.recordedAt DESC")
    List<PriceHistory> findRecentByAssetCode(String assetCode, LocalDateTime since);

    @Query("SELECT p FROM PriceHistory p WHERE p.assetType = :assetType ORDER BY p.recordedAt DESC")
    List<PriceHistory> findByAssetType(AssetType assetType);

    void deleteByRecordedAtBefore(LocalDateTime before);
}
