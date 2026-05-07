package com.trustpay.service;

import com.trustpay.enums.RiskLevel;
import com.trustpay.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * AI Explanation Generation Service.
 * Produces human-readable natural language explanations for fraud decisions
 * and calculates an AI confidence score based on signal consistency.
 */
@Slf4j
@Service
public class AiExplanationService {

    @Value("${trustpay.fraud.ai-confidence-base:0.85}")
    private double aiConfidenceBase;

    /**
     * Generate a natural language explanation for the AI's fraud assessment.
     */
    public String generateExplanation(Transaction transaction,
                                       List<String> triggeredRules,
                                       double riskScore,
                                       RiskLevel riskLevel,
                                       String anomalyExplanation) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("TrustPay AI assessed this transaction with a risk score of %.1f/100 (%s risk). ",
                riskScore, riskLevel.getDisplayName()));

        if (triggeredRules.isEmpty() && (anomalyExplanation == null || anomalyExplanation.isBlank())) {
            sb.append("No suspicious patterns were detected. Transaction appears consistent with normal activity.");
            return sb.toString();
        }

        if (!triggeredRules.isEmpty()) {
            sb.append("The following fraud indicators were detected: ");
            for (String rule : triggeredRules) {
                sb.append(explainRule(rule, transaction));
            }
        }

        if (anomalyExplanation != null && !anomalyExplanation.isBlank()
                && !anomalyExplanation.contains("matches established")) {
            sb.append("Behavioral anomaly: ").append(anomalyExplanation).append(" ");
        }

        // Risk-level conclusion
        sb.append(switch (riskLevel) {
            case CRITICAL -> "IMMEDIATE ACTION REQUIRED: This transaction exhibits multiple high-confidence fraud signals and has been automatically blocked.";
            case HIGH     -> "This transaction has been flagged for urgent review by the fraud analysis team.";
            case MEDIUM   -> "This transaction requires manual review before processing.";
            case LOW      -> "Transaction is being monitored but no immediate action is required.";
        });

        return sb.toString();
    }

    private String explainRule(String rule, Transaction transaction) {
        return switch (rule) {
            case "LARGE_AMOUNT"                   -> String.format("Transaction amount of $%,.2f exceeds the large-transaction threshold. ", transaction.getAmount());
            case "HIGH_VELOCITY"                  -> "Account showed unusually high transaction velocity within a short time window. ";
            case "UNUSUAL_HOURS"                  -> String.format("Transaction initiated at %d:00, which falls within high-risk late-night hours (midnight–4 AM). ", transaction.getTimestamp().getHour());
            case "ROUND_NUMBER_STRUCTURING"       -> String.format("Amount of $%,.2f is a suspicious round number, a common indicator of structuring. ", transaction.getAmount());
            case "RAPID_SEQUENTIAL_TRANSACTIONS"  -> "Multiple transactions were initiated in rapid succession (within 5 minutes). ";
            case "INTERNATIONAL_TRANSACTION"      -> String.format("Transaction originated from an international location: %s. ", transaction.getLocation());
            case "HIGH_RISK_COUNTRY"              -> String.format("Transaction originated from high-risk jurisdiction: %s. ", transaction.getLocation());
            case "HIGH_RISK_MERCHANT_CATEGORY"    -> String.format("Merchant category '%s' is associated with elevated fraud risk. ", transaction.getMerchantCategory());
            case "UNKNOWN_DEVICE"                 -> "Transaction was initiated from an unrecognized device that has not been previously associated with this account. ";
            default                               -> rule.replace('_', ' ') + ". ";
        };
    }

    /**
     * Calculate AI confidence score (0.0–1.0).
     * Higher when more corroborating signals align.
     */
    public BigDecimal calculateConfidenceScore(List<String> triggeredRules,
                                               double anomalyScore,
                                               double riskScore) {
        double confidence = aiConfidenceBase;

        // More rules = higher confidence (each adds 1–2%)
        confidence += Math.min(0.10, triggeredRules.size() * 0.02);

        // Strong anomaly score increases confidence
        if (anomalyScore >= 60) confidence += 0.04;
        else if (anomalyScore >= 30) confidence += 0.02;

        // Very high or very low risk scores = more confident decision
        if (riskScore >= 80 || riskScore <= 10) confidence += 0.03;

        // Single rule with low risk = lower confidence
        if (triggeredRules.size() == 1 && riskScore < 45) confidence -= 0.08;

        // No rules but flagged by anomaly = moderate confidence
        if (triggeredRules.isEmpty() && anomalyScore >= 40) confidence = 0.72;

        confidence = Math.min(0.99, Math.max(0.50, confidence));

        return BigDecimal.valueOf(confidence).setScale(4, RoundingMode.HALF_UP);
    }
}
