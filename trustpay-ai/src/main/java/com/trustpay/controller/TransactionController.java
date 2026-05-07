package com.trustpay.controller;

import com.trustpay.dto.TransactionDTO;
import com.trustpay.enums.TransactionStatus;
import com.trustpay.enums.TransactionType;
import com.trustpay.model.Account;
import com.trustpay.model.Transaction;
import com.trustpay.repository.AccountRepository;
import com.trustpay.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService  transactionService;
    private final AccountRepository   accountRepository;

    @GetMapping
    public String listTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model) {

        Page<TransactionDTO> txnPage = transactionService.getAllTransactions(page, size);
        model.addAttribute("txnPage",    txnPage);
        model.addAttribute("activePage", "transactions");
        return "transactions";
    }

    @GetMapping("/flagged")
    public String flaggedTransactions(Model model) {
        model.addAttribute("transactions", transactionService.getFlaggedTransactions());
        model.addAttribute("activePage", "transactions");
        model.addAttribute("filterLabel", "Flagged Transactions");
        return "transactions";
    }

    @GetMapping("/{txnId}")
    public String transactionDetail(@PathVariable String txnId, Model model) {
        Optional<TransactionDTO> txn = transactionService.findByTransactionId(txnId);
        if (txn.isEmpty()) return "redirect:/transactions";
        model.addAttribute("txn",        txn.get());
        model.addAttribute("activePage", "transactions");
        return "transaction-detail";
    }

    // ── Analyze New Transaction ────────────────────────────────────────────────

    @GetMapping("/analyze")
    public String analyzeForm(Model model) {
        model.addAttribute("activePage", "analyze");
        model.addAttribute("accounts",   accountRepository.findAll());
        model.addAttribute("txnTypes",   TransactionType.values());
        return "analyze";
    }

    @PostMapping("/analyze")
    public String submitAnalysis(
            @RequestParam String senderAccount,
            @RequestParam String receiverAccount,
            @RequestParam BigDecimal amount,
            @RequestParam String transactionType,
            @RequestParam(required = false) String description,
            RedirectAttributes redirectAttrs) {

        Optional<Account> sender = accountRepository.findByAccountNumber(senderAccount);
        if (sender.isEmpty()) {
            redirectAttrs.addFlashAttribute("error", "Sender account not found: " + senderAccount);
            return "redirect:/transactions/analyze";
        }

        // Build transaction — backend auto-derives context from customer profile
        Account acc = sender.get();
        String txnId = "TXN-LIVE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Transaction txn = Transaction.builder()
                .transactionId(txnId)
                .type(TransactionType.valueOf(transactionType))
                .status(TransactionStatus.PENDING)
                .amount(amount)
                .currency("USD")
                .timestamp(LocalDateTime.now())
                .description(description != null ? description : "Manual transaction submission")
                .sourceAccount(acc)
                .destinationAccountNumber(receiverAccount)
                // Auto-derive context from customer profile
                .location(deriveLocation(acc))
                .ipAddress(deriveIp(acc))
                .deviceId(deriveDevice(acc))
                .merchantCategory(deriveMerchantCategory(transactionType))
                .build();

        Transaction result = transactionService.submitTransaction(txn);
        redirectAttrs.addFlashAttribute("success", "Transaction analyzed. Risk Score: " + result.getRiskScore());
        return "redirect:/transactions/" + result.getTransactionId();
    }

    // ── Helper: derive context from customer profile ───────────────────────────

    private String deriveLocation(Account acc) {
        if (acc.getCustomer() != null) {
            return acc.getCustomer().getCity() + ", " + acc.getCustomer().getCountry();
        }
        return "Unknown";
    }

    private String deriveIp(Account acc) {
        // Simulate IP from customer city
        if (acc.getCustomer() != null) {
            String city = acc.getCustomer().getCity();
            return switch (city) {
                case "Bangalore", "Mumbai", "Delhi", "Chennai" -> "103.26." + (int)(Math.random()*255) + ".1";
                case "New York", "Chicago", "Boston"           -> "192.168." + (int)(Math.random()*255) + ".1";
                case "London"                                  -> "87.122." + (int)(Math.random()*255) + ".1";
                case "Paris"                                   -> "82.64." + (int)(Math.random()*255) + ".1";
                default                                        -> "10.0." + (int)(Math.random()*255) + ".1";
            };
        }
        return "0.0.0.0";
    }

    private String deriveDevice(Account acc) {
        if (acc.getCustomer() != null && acc.getCustomer().getRiskScore() != null
                && acc.getCustomer().getRiskScore().doubleValue() > 60) {
            return "UNKNOWN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return "DEV-" + (acc.getCustomer() != null
                ? acc.getCustomer().getCustomerId() : "USR") + "-01";
    }

    private String deriveMerchantCategory(String txnType) {
        return switch (txnType) {
            case "WIRE_TRANSFER"     -> "Wire Transfer";
            case "ATM_WITHDRAWAL"   -> "ATM";
            case "ONLINE_PAYMENT"   -> "E-Commerce";
            case "PURCHASE"         -> "Retail";
            case "TRANSFER"         -> "Personal Transfer";
            case "PAYMENT"          -> "Bill Payment";
            default                  -> "General";
        };
    }
}
