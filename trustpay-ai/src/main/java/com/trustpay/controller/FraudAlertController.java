package com.trustpay.controller;

import com.trustpay.enums.AlertStatus;
import com.trustpay.model.FraudAlert;
import com.trustpay.repository.FraudAlertRepository;
import com.trustpay.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/alerts")
public class FraudAlertController {

    private final FraudAlertRepository fraudAlertRepository;
    private final AuditService         auditService;

    @GetMapping
    public String listAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model) {

        Page<FraudAlert> alertPage = fraudAlertRepository
                .findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
        model.addAttribute("alertPage",   alertPage);
        model.addAttribute("openAlerts",  fraudAlertRepository.findActiveAlerts());
        model.addAttribute("activePage",  "alerts");
        return "fraud-alerts";
    }

    @PostMapping("/{alertId}/approve")
    public String approveAlert(@PathVariable String alertId, RedirectAttributes ra) {
        return updateAlertStatus(alertId, AlertStatus.FALSE_POSITIVE, "APPROVED (False Positive)", ra);
    }

    @PostMapping("/{alertId}/confirm-fraud")
    public String confirmFraud(@PathVariable String alertId, RedirectAttributes ra) {
        return updateAlertStatus(alertId, AlertStatus.CONFIRMED_FRAUD, "CONFIRMED as FRAUD", ra);
    }

    @PostMapping("/{alertId}/investigate")
    public String investigate(@PathVariable String alertId, RedirectAttributes ra) {
        return updateAlertStatus(alertId, AlertStatus.INVESTIGATING, "moved to INVESTIGATING", ra);
    }

    @PostMapping("/{alertId}/resolve")
    public String resolve(@PathVariable String alertId, RedirectAttributes ra) {
        return updateAlertStatus(alertId, AlertStatus.RESOLVED, "RESOLVED", ra);
    }

    private String updateAlertStatus(String alertId, AlertStatus newStatus, String label, RedirectAttributes ra) {
        Optional<FraudAlert> alertOpt = fraudAlertRepository.findByAlertId(alertId);
        if (alertOpt.isPresent()) {
            FraudAlert alert = alertOpt.get();
            alert.setStatus(newStatus);
            if (newStatus == AlertStatus.RESOLVED || newStatus == AlertStatus.CONFIRMED_FRAUD
                    || newStatus == AlertStatus.FALSE_POSITIVE) {
                alert.setResolvedAt(LocalDateTime.now());
            }
            fraudAlertRepository.save(alert);
            auditService.log("ALERT_" + newStatus.name(), "ALERT", alertId,
                    "BANKING_OFFICER", "Alert " + label, "INFO");
            ra.addFlashAttribute("success", "Alert " + alertId + " → " + label);
        }
        return "redirect:/alerts";
    }
}
