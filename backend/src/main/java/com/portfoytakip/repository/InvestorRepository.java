package com.portfoytakip.repository;

import com.portfoytakip.model.Investor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvestorRepository extends JpaRepository<Investor, Long> {

    Optional<Investor> findByEmail(String email);

    List<Investor> findAllByOrderByNameAsc();

    @Query("SELECT i FROM Investor i LEFT JOIN FETCH i.investments WHERE i.id = :id")
    Optional<Investor> findByIdWithInvestments(Long id);

    @Query("SELECT i FROM Investor i LEFT JOIN FETCH i.cashFlows WHERE i.id = :id")
    Optional<Investor> findByIdWithCashFlows(Long id);
}
