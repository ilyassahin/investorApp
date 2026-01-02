package com.portfoytakip.controller;

import com.portfoytakip.dto.CreateInvestmentRequest;
import com.portfoytakip.dto.InvestmentDTO;
import com.portfoytakip.service.InvestmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/investments")
@RequiredArgsConstructor
@Tag(name = "Investments", description = "Yatırım yönetimi API'leri")
@CrossOrigin
public class InvestmentController {

    private final InvestmentService investmentService;

    @GetMapping
    @Operation(summary = "Tüm aktif yatırımları listele")
    public ResponseEntity<List<InvestmentDTO>> getAllActiveInvestments() {
        return ResponseEntity.ok(investmentService.getAllActiveInvestments());
    }

    @GetMapping("/investor/{investorId}")
    @Operation(summary = "Yatırımcının tüm yatırımlarını listele")
    public ResponseEntity<List<InvestmentDTO>> getInvestmentsByInvestor(@PathVariable Long investorId) {
        return ResponseEntity.ok(investmentService.getInvestmentsByInvestorId(investorId));
    }

    @GetMapping("/investor/{investorId}/active")
    @Operation(summary = "Yatırımcının aktif yatırımlarını listele")
    public ResponseEntity<List<InvestmentDTO>> getActiveInvestmentsByInvestor(@PathVariable Long investorId) {
        return ResponseEntity.ok(investmentService.getActiveInvestmentsByInvestorId(investorId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Yatırım detayını getir")
    public ResponseEntity<InvestmentDTO> getInvestmentById(@PathVariable Long id) {
        return ResponseEntity.ok(investmentService.getInvestmentById(id));
    }

    @PostMapping
    @Operation(summary = "Yeni yatırım ekle")
    public ResponseEntity<InvestmentDTO> createInvestment(@Valid @RequestBody CreateInvestmentRequest request) {
        InvestmentDTO created = investmentService.createInvestment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Yatırım güncelle")
    public ResponseEntity<InvestmentDTO> updateInvestment(@PathVariable Long id,
            @Valid @RequestBody CreateInvestmentRequest request) {
        return ResponseEntity.ok(investmentService.updateInvestment(id, request));
    }

    @PostMapping("/{id}/sell")
    @Operation(summary = "Yatırım sat")
    public ResponseEntity<InvestmentDTO> sellInvestment(
            @PathVariable Long id,
            @RequestBody Map<String, Object> sellRequest) {

        BigDecimal soldPrice = new BigDecimal(sellRequest.get("soldPrice").toString());
        LocalDate soldDate = LocalDate.parse(sellRequest.get("soldDate").toString());

        return ResponseEntity.ok(investmentService.sellInvestment(id, soldPrice, soldDate));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Yatırım sil")
    public ResponseEntity<Void> deleteInvestment(@PathVariable Long id) {
        investmentService.deleteInvestment(id);
        return ResponseEntity.noContent().build();
    }
}
