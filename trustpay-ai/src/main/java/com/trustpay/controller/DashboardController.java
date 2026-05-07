package com.trustpay.controller;

import com.trustpay.dto.DashboardStatsDTO;
import com.trustpay.service.DashboardService;
import com.trustpay.service.TransactionService;
import com.trustpay.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService   dashboardService;
    private final TransactionService transactionService;
    private final AuditService       auditService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        DashboardStatsDTO stats = dashboardService.buildDashboardStats();
        model.addAttribute("stats",           stats);
        model.addAttribute("recentTxns",      transactionService.getLatestTransactions(10));
        model.addAttribute("recentLogs",      auditService.getLatestLogs(8));
        model.addAttribute("highRiskTxns",    transactionService.getHighRiskTransactions());
        model.addAttribute("activePage",      "dashboard");
        return "dashboard";
    }
}
