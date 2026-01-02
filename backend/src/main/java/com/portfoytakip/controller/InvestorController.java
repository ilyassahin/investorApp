package com.portfoytakip.controller;

import com.portfoytakip.dto.DashboardDTO;
import com.portfoytakip.dto.InvestorDTO;
import com.portfoytakip.service.DashboardService;
import com.portfoytakip.service.InvestorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/investors")
@RequiredArgsConstructor
@Tag(name = "Investors", description = "Yatırımcı yönetimi API'leri")
@CrossOrigin
public class InvestorController {

    private final InvestorService investorService;
    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Tüm yatırımcıları listele")
    public ResponseEntity<List<InvestorDTO>> getAllInvestors() {
        return ResponseEntity.ok(investorService.getAllInvestors());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Yatırımcı detayını getir")
    public ResponseEntity<InvestorDTO> getInvestorById(@PathVariable Long id) {
        return ResponseEntity.ok(investorService.getInvestorById(id));
    }

    @PostMapping
    @Operation(summary = "Yeni yatırımcı ekle")
    public ResponseEntity<InvestorDTO> createInvestor(@Valid @RequestBody InvestorDTO dto) {
        InvestorDTO created = investorService.createInvestor(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Yatırımcı güncelle")
    public ResponseEntity<InvestorDTO> updateInvestor(@PathVariable Long id, @Valid @RequestBody InvestorDTO dto) {
        return ResponseEntity.ok(investorService.updateInvestor(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Yatırımcı sil")
    public ResponseEntity<Void> deleteInvestor(@PathVariable Long id) {
        investorService.deleteInvestor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/dashboard")
    @Operation(summary = "Yatırımcı dashboard özeti")
    public ResponseEntity<DashboardDTO> getDashboard(@PathVariable Long id) {
        return ResponseEntity.ok(dashboardService.getDashboard(id));
    }
}
