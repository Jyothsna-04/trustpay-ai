package com.trustpay.controller;

import com.trustpay.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    public String listAccounts(Model model) {
        model.addAttribute("customers",      accountService.getAllCustomers());
        model.addAttribute("accounts",       accountService.getAllAccounts());
        model.addAttribute("highRisk",       accountService.getHighRiskCustomers());
        model.addAttribute("totalAUM",       accountService.getTotalAUM());
        model.addAttribute("activePage",     "accounts");
        return "accounts";
    }
}
