package com.trustpay.service;

import com.trustpay.model.Transaction;
import com.trustpay.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Rule Engine Service — applies deterministic business rules to flag suspicious transactions.
 * Each rule returns a score contribution (0–25) and appends to a rule list.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RuleEngineService {

    private final TransactionRepository transactionRepository;

    @Value("${trustpay.fraud.large-transaction-threshold:10000.00}")
    private BigDecimal largeTransactionThreshold;

    @Value("${trustpay.fraud.max-transactions-per-hour:10}")
    private int maxTransactionsPerHour;

    @Value("${trustpay.fraud.velocity-window-minutes:60}")
    private int velocityWindowMinutes;

    /**
     * Evaluate all rules against a transaction.
     * @return RuleResult containing total score and triggered rule names
     */
    public RuleResult evaluate(Transaction transaction) {
        List<String> triggeredRules = new ArrayList<>();
        double totalScore = 0.0;

        // Rule 1: Large transaction amount
        totalScore += ruleLargeAmount(transaction, triggeredRules);

        // Rule 2: Velocity check — too many transactions in short window
        totalScore += ruleVelocityCheck(transaction, triggeredRules);

        // Rule 3: Unusual hours (midnight transactions)
        totalScore += ruleUnusualHours(transaction, triggeredRules);

        // Rule 4: Round number transactions (structuring indicator)
        totalScore += ruleRoundNumber(transaction, triggeredRules);

        // Rule 5: Rapid sequential transactions (< 5 mins apart)
        totalScore += ruleRapidSequential(transaction, triggeredRules);

        // Rule 6: International / foreign location
        totalScore += ruleInternationalTransaction(transaction, triggeredRules);

        // Rule 7: High-risk merchant category
        totalScore += ruleHighRiskMerchant(transaction, triggeredRules);

        // Rule 8: New device / IP mismatch
        totalScore += ruleNewDevice(transaction, triggeredRules);

        log.debug("Rules evaluated for txn {}: score={}, rules={}", 
                  transaction.getTransactionId(), totalScore, triggeredRules);

        return new RuleResult(totalScore, triggeredRules);
    }

    private double ruleLargeAmount(Transaction t, List<String> rules) {
        if (t.getAmount().compareTo(largeTransactionThreshold) > 0) {
            rules.add("LARGE_AMOUNT");
            double excess = t.getAmount().doubleValue() / largeTransactionThreshold.doubleValue();
            return Math.min(25.0, 15.0 + excess * 2);
        }
        return 0.0;
    }

    private double ruleVelocityCheck(Transaction t, List<String> rules) {
        if (t.getSourceAccount() == null) return 0.0;
        LocalDateTime windowStart = t.getTimestamp().minusMinutes(velocityWindowMinutes);
        List<Transaction> recent = transactionRepository
                .findByAccountAndTimeWindow(t.getSourceAccount().getId(), windowStart);
        if (recent.size() > maxTransactionsPerHour) {
            rules.add("HIGH_VELOCITY");
            return Math.min(25.0, 10.0 + (recent.size() - maxTransactionsPerHour) * 2.5);
        }
        return 0.0;
    }

    private double ruleUnusualHours(Transaction t, List<String> rules) {
        int hour = t.getTimestamp().getHour();
        if (hour >= 0 && hour <= 4) {
            rules.add("UNUSUAL_HOURS");
            return 15.0;
        }
        return 0.0;
    }

    private double ruleRoundNumber(Transaction t, List<String> rules) {
        BigDecimal amount = t.getAmount();
        if (amount.scale() <= 0 || amount.remainder(BigDecimal.valueOf(1000)).compareTo(BigDecimal.ZERO) == 0) {
            if (amount.compareTo(BigDecimal.valueOf(5000)) >= 0) {
                rules.add("ROUND_NUMBER_STRUCTURING");
                return 10.0;
            }
        }
        return 0.0;
    }

    private double ruleRapidSequential(Transaction t, List<String> rules) {
        if (t.getSourceAccount() == null) return 0.0;
        LocalDateTime fiveMinutesAgo = t.getTimestamp().minusMinutes(5);
        List<Transaction> rapid = transactionRepository
                .findByAccountAndTimeWindow(t.getSourceAccount().getId(), fiveMinutesAgo);
        if (rapid.size() >= 3) {
            rules.add("RAPID_SEQUENTIAL_TRANSACTIONS");
            return 20.0;
        }
        return 0.0;
    }

    private double ruleInternationalTransaction(Transaction t, List<String> rules) {
        if (t.getLocation() != null) {
            String loc = t.getLocation().toLowerCase();
            if (loc.contains("nigeria") || loc.contains("ukraine") || loc.contains("romania")
                    || loc.contains("cambodia") || loc.contains("venezuela")) {
                rules.add("HIGH_RISK_COUNTRY");
                return 25.0;
            }
            if (!loc.contains("usa") && !loc.contains("united states") && !loc.contains("uk")
                    && !loc.contains("canada") && !loc.contains("australia")) {
                rules.add("INTERNATIONAL_TRANSACTION");
                return 8.0;
            }
        }
        return 0.0;
    }

    private double ruleHighRiskMerchant(Transaction t, List<String> rules) {
        if (t.getMerchantCategory() != null) {
            String cat = t.getMerchantCategory().toLowerCase();
            if (cat.contains("crypto") || cat.contains("gambling") || cat.contains("casino")
                    || cat.contains("wire") || cat.contains("forex")) {
                rules.add("HIGH_RISK_MERCHANT_CATEGORY");
                return 20.0;
            }
        }
        return 0.0;
    }

    private double ruleNewDevice(Transaction t, List<String> rules) {
        if (t.getDeviceId() != null && t.getDeviceId().startsWith("UNKNOWN-")) {
            rules.add("UNKNOWN_DEVICE");
            return 12.0;
        }
        return 0.0;
    }

    // ─── Inner Result Record ───────────────────────────────────────────────────

    public record RuleResult(double score, List<String> triggeredRules) {
        public String getTriggeredRulesAsString() {
            return String.join(", ", triggeredRules);
        }

        public boolean hasAnyRuleTriggered() {
            return !triggeredRules.isEmpty();
        }
    }
}
