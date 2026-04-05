package com.finance.FinanceApp.controller;

import com.finance.FinanceApp.dto.DashboardResponseDTO;
import com.finance.FinanceApp.dto.MonthlyTrendDTO;
import com.finance.FinanceApp.model.FinancialRecord;
import com.finance.FinanceApp.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardResponseDTO> getSummary() {
        return ResponseEntity.ok(dashboardService.getDashboardSummary());
    }

    @GetMapping("/trends")
    public ResponseEntity<List<MonthlyTrendDTO>> getTrends() {
        return ResponseEntity.ok(dashboardService.getMonthlyTrends());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<FinancialRecord>> getRecentActivity(
            @RequestParam(defaultValue = "10") int count) {
        return ResponseEntity.ok(dashboardService.getRecentActivity(count));
    }
}