package com.portfoytakip.repository;

import com.portfoytakip.model.InflationData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InflationDataRepository extends JpaRepository<InflationData, Long> {

    Optional<InflationData> findByYearMonth(String yearMonth);

    @Query("SELECT i FROM InflationData i ORDER BY i.yearMonth DESC")
    List<InflationData> findAllOrderByYearMonthDesc();

    Optional<InflationData> findTopByOrderByYearMonthDesc();

    @Query("SELECT i FROM InflationData i WHERE i.yearMonth BETWEEN :startYearMonth AND :endYearMonth ORDER BY i.yearMonth")
    List<InflationData> findByYearMonthBetween(String startYearMonth, String endYearMonth);
}
