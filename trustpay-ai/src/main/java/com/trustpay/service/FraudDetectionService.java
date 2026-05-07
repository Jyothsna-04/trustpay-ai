package com.trustpay.service;

import com.trustpay.enums.AlertStatus;
import com.trustpay.enums.RiskLevel;
import com.trustpay.enums.TransactionStatus;
import com.trustpay.model.FraudAlert;
import com.trustpay.model.Transaction;
import com.trustpay.repository.FraudAlertRepository;
import com.trustpay.repository.TransactionRepository;
import com.trustpay.service.AnomalyAnalysisService.AnomalyResult;
import com.trustpay.service.RiskScoreService.RiskScoreResult;
import com.trustpay.service.RuleEngineService.RuleResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Fraud Detection Service — the central orchestrator.
 * Coordinates: RuleEngine → AnomalyAnalysis → RiskScore → AiExplanation → Alert creation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FraudDetectionService {

    private final RuleEngineService       ruleEngineService;
    private final AnomalyAnalysisService  anomalyAnalysisService;
    private final RiskScoreService        riskScoreService;
    private final AiExplanationService    aiExplanationService;
    private final TransactionRepository   transactionRepository;
    private final FraudAlertRepository    fraudAlertRepository;
    private final AuditService            auditService;

    private static final double FRAUD_FLAG_THRESHOLD    = 40.0;
    private static final double AUTO_BLOCK_THRESHOLD    = 85.0;

    /**
     * Full AI pipeline: analyze a transaction end-to-end.
     */
    @Transactional
    public Transaction analyzeTransaction(Transaction transaction) {
        log.info("Starting fraud analysis for transaction: {}", transaction.getTransactionId());

        // ── Step 1: Rule Engine ────────────────────────────────────────────────
        RuleResult ruleResult = ruleEngineService.evaluate(transaction);

        // ── Step 2: Behavioral Anomaly Analysis ────────────────────────────────
        AnomalyResult anomalyResult = anomalyAnalysisService.analyze(transaction);

        // ── Step 3: Risk Score Calculation ────────────────────────────────────
        RiskScoreResult riskResult = riskScoreService.calculate(
                ruleResult.score(), anomalyResult.anomalyScore(), transaction);

        // ── Step 4: AI Confidence Score ───────────────────────────────────────
        BigDecimal confidenceScore = aiExplanationService.calculateConfidenceScore(
                ruleResult.triggeredRules(), anomalyResult.anomalyScore(), riskResult.score().doubleValue());

        // ── Step 5: AI Explanation Generation ────────────────────────────────
        String explanation = aiExplanationService.generateExplanation(
                transaction, ruleResult.triggeredRules(),
                riskResult.score().doubleValue(), riskResult.riskLevel(),
                anomalyResult.explanation());

        // ── Step 6: Update Transaction with AI Results ────────────────────────
        transaction.setRiskScore(riskResult.score());
        transaction.setRiskLevel(riskResult.riskLevel());
        transaction.setAiConfidenceScore(confidenceScore);
        transaction.setAiExplanation(explanation);
        transaction.setTriggeredRules(ruleResult.getTriggeredRulesAsString());
        transaction.setAnomalous(anomalyResult.isAnomalous());

        double score = riskResult.score().doubleValue();
        boolean shouldFlag = score >= FRAUD_FLAG_THRESHOLD || ruleResult.hasAnyRuleTriggered();

        if (shouldFlag) {
            transaction.setFlaggedForFraud(true);

            if (score >= AUTO_BLOCK_THRESHOLD) {
                transaction.setStatus(TransactionStatus.BLOCKED);
                log.warn("Transaction {} AUTO-BLOCKED. Risk score: {}", transaction.getTransactionId(), score);
            } else {
                transaction.setStatus(TransactionStatus.FLAGGED);
            }
        }

        Transaction saved = transactionRepository.save(transaction);

        // ── Step 7: Create Fraud Alert if needed ──────────────────────────────
        if (shouldFlag) {
            createFraudAlert(saved, riskResult, confidenceScore, explanation);
            auditService.logTransactionFlagged(saved.getTransactionId(), score);

            if (ruleResult.hasAnyRuleTriggered()) {
                ruleResult.triggeredRules().forEach(rule ->
                        auditService.logRuleTriggered(rule, saved.getTransactionId()));
            }
        }

        return saved;
    }

    @SuppressWarnings("null")
    private void createFraudAlert(Transaction transaction, RiskScoreResult riskResult,
                                   BigDecimal confidenceScore, String explanation) {
        String alertId = "ALT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        FraudAlert alert = FraudAlert.builder()
                .alertId(alertId)
                .transaction(transaction)
                .customer(transaction.getSourceAccount() != null
                        ? transaction.getSourceAccount().getCustomer() : null)
                .riskLevel(riskResult.riskLevel())
                .status(riskResult.riskLevel() == RiskLevel.CRITICAL
                        ? AlertStatus.ESCALATED : AlertStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .alertReason(transaction.getTriggeredRules())
                .aiSummary(explanation)
                .riskScore(riskResult.score())
                .confidenceScore(confidenceScore)
                .assignedAnalyst(assignAnalyst(riskResult.riskLevel()))
                .autoResolved(false)
                .build();

        FraudAlert saved = fraudAlertRepository.save(alert);
        auditService.logAlertCreated(saved.getAlertId(), transaction.getTransactionId());

        log.info("Fraud alert {} created for transaction {} [{}]",
                alertId, transaction.getTransactionId(), riskResult.riskLevel());
    }

    private String assignAnalyst(RiskLevel level) {
        return switch (level) {
            case CRITICAL -> "Senior Analyst — Team Alpha";
            case HIGH     -> "Analyst — Team Beta";
            case MEDIUM   -> "Analyst — Team Gamma";
            case LOW      -> "Auto-Monitor";
        };
    }
}
