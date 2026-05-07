package com.trustpay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {

    // Transaction Stats
    private long totalTransactions;
    private long transactionsToday;
    private long flaggedTransactions;
    private long anomalousTransactions;
    private BigDecimal totalVolumeToday;
    private BigDecimal totalVolumeThisMonth;

    // Account Stats
    private long totalAccounts;
    private long activeAccounts;
    private BigDecimal totalAssetsUnderManagement;

    // Customer Stats
    private long totalCustomers;
    private long activeCustomers;
    private long verifiedCustomers;

    // Alert Stats
    private long openAlerts;
    private long criticalAlerts;
    private long alertsToday;

    // Risk Distribution (percentages)
    private double lowRiskPercent;
    private double mediumRiskPercent;
    private double highRiskPercent;
    private double criticalRiskPercent;

    // Fraud Rate
    private double fraudDetectionRate;
    private double aiAccuracyScore;
}
