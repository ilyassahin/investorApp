package com.portfoytakip.controller;

import com.portfoytakip.dto.CashFlowDTO;
import com.portfoytakip.dto.CreateCashFlowRequest;
import com.portfoytakip.service.CashFlowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cash-flows")
@RequiredArgsConstructor
@Tag(name = "Cash Flows", description = "Para hareketi yönetimi API'leri")
@CrossOrigin
public class CashFlowController {

    private final CashFlowService cashFlowService;

    @GetMapping("/investor/{investorId}")
    @Operation(summary = "Yatırımcının para hareketlerini listele")
    public ResponseEntity<List<CashFlowDTO>> getCashFlowsByInvestor(@PathVariable Long investorId) {
        return ResponseEntity.ok(cashFlowService.getCashFlowsByInvestorId(investorId));
    }

    @PostMapping
    @Operation(summary = "Yeni para hareketi ekle")
    public ResponseEntity<CashFlowDTO> createCashFlow(@Valid @RequestBody CreateCashFlowRequest request) {
        CashFlowDTO created = cashFlowService.createCashFlow(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Para hareketi sil")
    public ResponseEntity<Void> deleteCashFlow(@PathVariable Long id) {
        cashFlowService.deleteCashFlow(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/investor/{investorId}/summary")
    @Operation(summary = "Yatırımcının para hareketi özeti")
    public ResponseEntity<Map<String, BigDecimal>> getCashFlowSummary(@PathVariable Long investorId) {
        Map<String, BigDecimal> summary = Map.of(
                "totalDeposits", cashFlowService.getTotalDeposits(investorId),
                "totalWithdrawals", cashFlowService.getTotalWithdrawals(investorId),
                "netCashFlow", cashFlowService.getNetCashFlow(investorId));
        return ResponseEntity.ok(summary);
    }
}
