package com.trustpay.service;

import com.trustpay.dto.DashboardStatsDTO;
import com.trustpay.enums.RiskLevel;
import com.trustpay.repository.FraudAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionService   transactionService;
    private final AccountService       accountService;
    private final FraudAlertRepository fraudAlertRepository;

    public DashboardStatsDTO buildDashboardStats() {
        long totalTxns    = transactionService.countToday() > 0
                ? transactionService.countToday() : 0;
        long flagged      = transactionService.countFlagged();
        long anomalous    = transactionService.countAnomalous();
        long openAlerts   = fraudAlertRepository.countOpenAlerts();
        long alertsToday  = fraudAlertRepository.countAlertsSince(
                LocalDateTime.now().toLocalDate().atStartOfDay());

        BigDecimal volToday = transactionService.volumeToday();
        BigDecimal volMonth = transactionService.volumeThisMonth();
        BigDecimal aum      = accountService.getTotalAUM();

        // Risk level distribution
        List<Object[]> riskDist = transactionService.getCountByRiskLevel();
        long[] riskCounts = computeRiskCounts(riskDist);
        long totalWithRisk = riskCounts[0] + riskCounts[1] + riskCounts[2] + riskCounts[3];

        double lowPct      = totalWithRisk > 0 ? (riskCounts[0] * 100.0 / totalWithRisk) : 0;
        double medPct      = totalWithRisk > 0 ? (riskCounts[1] * 100.0 / totalWithRisk) : 0;
        double highPct     = totalWithRisk > 0 ? (riskCounts[2] * 100.0 / totalWithRisk) : 0;
        double criticalPct = totalWithRisk > 0 ? (riskCounts[3] * 100.0 / totalWithRisk) : 0;

        // Fraud detection rate
        long allTxns = totalWithRisk > 0 ? totalWithRisk : 1;
        double fraudRate = flagged > 0 ? BigDecimal.valueOf(flagged * 100.0 / allTxns)
                .setScale(1, RoundingMode.HALF_UP).doubleValue() : 0.0;

        long criticalAlerts = riskCounts[3];

        return DashboardStatsDTO.builder()
                .totalTransactions(allTxns)
                .transactionsToday(totalTxns)
                .flaggedTransactions(flagged)
                .anomalousTransactions(anomalous)
                .totalVolumeToday(volToday)
                .totalVolumeThisMonth(volMonth)
                .totalAccounts(accountService.countActiveAccounts())
                .activeAccounts(accountService.countActiveAccounts())
                .totalAssetsUnderManagement(aum)
                .totalCustomers(accountService.countActiveCustomers())
                .activeCustomers(accountService.countActiveCustomers())
                .verifiedCustomers(accountService.countVerifiedCustomers())
                .openAlerts(openAlerts)
                .criticalAlerts(criticalAlerts)
                .alertsToday(alertsToday)
                .lowRiskPercent(round(lowPct))
                .mediumRiskPercent(round(medPct))
                .highRiskPercent(round(highPct))
                .criticalRiskPercent(round(criticalPct))
                .fraudDetectionRate(fraudRate)
                .aiAccuracyScore(94.7)
                .build();
    }

    private long[] computeRiskCounts(List<Object[]> data) {
        long[] counts = new long[4]; // LOW, MEDIUM, HIGH, CRITICAL
        for (Object[] row : data) {
            RiskLevel level = (RiskLevel) row[0];
            long count = (Long) row[1];
            switch (level) {
                case LOW      -> counts[0] += count;
                case MEDIUM   -> counts[1] += count;
                case HIGH     -> counts[2] += count;
                case CRITICAL -> counts[3] += count;
            }
        }
        return counts;
    }

    private double round(double val) {
        return BigDecimal.valueOf(val).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
