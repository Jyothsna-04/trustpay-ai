package com.trustpay.controller;

import com.trustpay.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/audit")
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public String auditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        model.addAttribute("logPage",    auditService.getAllLogs(page, size));
        model.addAttribute("criticals",  auditService.countCriticalEventsToday());
        model.addAttribute("activePage", "audit");
        return "audit-logs";
    }
}
