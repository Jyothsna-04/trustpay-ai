package com.trustpay.service;

import com.trustpay.model.Account;
import com.trustpay.model.Transaction;
import com.trustpay.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Behavior-Aware Anomaly Analysis Service.
 * Compares current transaction against historical behavioral baseline.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnomalyAnalysisService {

    private final TransactionRepository transactionRepository;

    private static final int HISTORY_DAYS = 30;
    private static final double STDDEV_THRESHOLD = 2.5;

    /**
     * Analyze a transaction for behavioral anomalies.
     * Returns an anomaly score (0–100).
     */
    public AnomalyResult analyze(Transaction transaction) {
        if (transaction.getSourceAccount() == null) {
            return new AnomalyResult(0.0, false, "No account context for behavioral analysis.");
        }

        Account account = transaction.getSourceAccount();
        LocalDateTime historyStart = transaction.getTimestamp().minusDays(HISTORY_DAYS);
        List<Transaction> history = transactionRepository
                .findByAccountAndTimeWindow(account.getId(), historyStart);

        if (history.isEmpty()) {
            return new AnomalyResult(10.0, false, "New account — no behavioral baseline established.");
        }

        double anomalyScore = 0.0;
        StringBuilder reasons = new StringBuilder();

        // Check 1: Amount deviation from historical average
        double amountDeviation = checkAmountDeviation(transaction, history, reasons);
        anomalyScore += amountDeviation;

        // Check 2: Time-of-day pattern deviation
        double timeDeviation = checkTimePattern(transaction, history, reasons);
        anomalyScore += timeDeviation;

        // Check 3: Transaction frequency spike
        double frequencySpike = checkFrequencySpike(transaction, history, reasons);
        anomalyScore += frequencySpike;

        // Check 4: New merchant / location pattern
        double locationAnomaly = checkLocationPattern(transaction, history, reasons);
        anomalyScore += locationAnomaly;

        anomalyScore = Math.min(100.0, anomalyScore);
        boolean isAnomalous = anomalyScore >= 40.0;

        if (reasons.isEmpty()) {
            reasons.append("Transaction matches established behavioral patterns.");
        }

        log.debug("Anomaly analysis for txn {}: score={}, anomalous={}",
                  transaction.getTransactionId(), anomalyScore, isAnomalous);

        return new AnomalyResult(anomalyScore, isAnomalous, reasons.toString().trim());
    }

    private double checkAmountDeviation(Transaction t, List<Transaction> history, StringBuilder reasons) {
        DoubleSummaryStatistics stats = history.stream()
                .mapToDouble(tx -> tx.getAmount().doubleValue())
                .summaryStatistics();

        double mean = stats.getAverage();
        double current = t.getAmount().doubleValue();

        if (stats.getCount() < 3) return 0.0;

        double variance = history.stream()
                .mapToDouble(tx -> Math.pow(tx.getAmount().doubleValue() - mean, 2))
                .average().orElse(0.0);
        double stdDev = Math.sqrt(variance);

        if (stdDev == 0) return 0.0;

        double zScore = Math.abs(current - mean) / stdDev;
        if (zScore > STDDEV_THRESHOLD) {
            reasons.append(String.format("Amount $%.2f is %.1f std deviations from average $%.2f. ",
                    current, zScore, mean));
            return Math.min(35.0, zScore * 8);
        }
        return 0.0;
    }

    private double checkTimePattern(Transaction t, List<Transaction> history, StringBuilder reasons) {
        int currentHour = t.getTimestamp().getHour();
        OptionalDouble avgHour = history.stream()
                .mapToInt(tx -> tx.getTimestamp().getHour())
                .average();

        if (avgHour.isEmpty()) return 0.0;

        double diff = Math.abs(currentHour - avgHour.getAsDouble());
        if (diff > 8) {
            reasons.append(String.format("Transaction at hour %d deviates from typical hour %.0f. ",
                    currentHour, avgHour.getAsDouble()));
            return 15.0;
        }
        return 0.0;
    }

    private double checkFrequencySpike(Transaction t, List<Transaction> history, StringBuilder reasons) {
        // Average daily transaction count
        double avgDaily = history.size() / (double) HISTORY_DAYS;
        // Today's count
        LocalDateTime todayStart = t.getTimestamp().toLocalDate().atStartOfDay();
        long todayCount = history.stream()
                .filter(tx -> tx.getTimestamp().isAfter(todayStart))
                .count();

        if (avgDaily > 0 && todayCount > avgDaily * 3) {
            reasons.append(String.format("Today's %d transactions is %.1fx above daily average. ",
                    todayCount, todayCount / avgDaily));
            return 20.0;
        }
        return 0.0;
    }

    private double checkLocationPattern(Transaction t, List<Transaction> history, StringBuilder reasons) {
        if (t.getLocation() == null) return 0.0;

        boolean locationSeen = history.stream()
                .anyMatch(tx -> t.getLocation().equalsIgnoreCase(tx.getLocation()));

        if (!locationSeen) {
            boolean anyLocation = history.stream().anyMatch(tx -> tx.getLocation() != null);
            if (anyLocation) {
                reasons.append(String.format("New location '%s' not seen in transaction history. ", t.getLocation()));
                return 15.0;
            }
        }
        return 0.0;
    }

    // ─── Inner Result Record ───────────────────────────────────────────────────

    public record AnomalyResult(double anomalyScore, boolean isAnomalous, String explanation) {}
}
