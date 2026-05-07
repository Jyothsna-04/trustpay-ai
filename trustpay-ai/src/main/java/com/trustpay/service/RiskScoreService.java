package com.trustpay.service;

import com.trustpay.enums.RiskLevel;
import com.trustpay.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Risk Score Calculation Service.
 * Combines rule engine score + anomaly score + contextual factors
 * into a final 0–100 risk score and assigns a RiskLevel.
 */
@Slf4j
@Service
public class RiskScoreService {

    @Value("${trustpay.fraud.high-risk-threshold:75.0}")
    private double highRiskThreshold;

    @Value("${trustpay.fraud.medium-risk-threshold:40.0}")
    private double mediumRiskThreshold;

    private static final double RULE_WEIGHT       = 0.50;
    private static final double ANOMALY_WEIGHT    = 0.35;
    private static final double CONTEXTUAL_WEIGHT = 0.15;

    /**
     * Calculate final risk score combining all signals.
     */
    public RiskScoreResult calculate(double ruleScore, double anomalyScore, Transaction transaction) {

        double contextualScore = computeContextualScore(transaction);

        // Weighted composite score
        double composite = (ruleScore       * RULE_WEIGHT)
                         + (anomalyScore    * ANOMALY_WEIGHT)
                         + (contextualScore * CONTEXTUAL_WEIGHT);

        composite = Math.min(100.0, Math.max(0.0, composite));

        RiskLevel level = classifyRisk(composite);
        BigDecimal scoreDecimal = BigDecimal.valueOf(composite).setScale(2, RoundingMode.HALF_UP);

        log.debug("Risk score: rule={}, anomaly={}, contextual={}, composite={}",
                  ruleScore, anomalyScore, contextualScore, composite);

        return new RiskScoreResult(scoreDecimal, level);
    }

    private double computeContextualScore(Transaction transaction) {
        double score = 0.0;

        // Large amounts boost risk
        if (transaction.getAmount().compareTo(BigDecimal.valueOf(50000)) > 0) score += 30.0;
        else if (transaction.getAmount().compareTo(BigDecimal.valueOf(20000)) > 0) score += 20.0;
        else if (transaction.getAmount().compareTo(BigDecimal.valueOf(10000)) > 0) score += 10.0;

        // Wire transfers are higher risk
        if (transaction.getType() != null) {
            switch (transaction.getType()) {
                case WIRE_TRANSFER -> score += 15.0;
                case ATM_WITHDRAWAL -> score += 10.0;
                case ONLINE_PAYMENT -> score += 5.0;
                default -> {}
            }
        }

        return Math.min(100.0, score);
    }

    private RiskLevel classifyRisk(double score) {
        if (score >= 85.0) return RiskLevel.CRITICAL;
        if (score >= highRiskThreshold) return RiskLevel.HIGH;
        if (score >= mediumRiskThreshold) return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    // ─── Inner Result Record ───────────────────────────────────────────────────

    public record RiskScoreResult(BigDecimal score, RiskLevel riskLevel) {}
}
