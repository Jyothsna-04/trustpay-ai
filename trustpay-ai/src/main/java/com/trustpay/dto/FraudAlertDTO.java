package com.trustpay.dto;

import com.trustpay.enums.AlertStatus;
import com.trustpay.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlertDTO {

    private String alertId;
    private String transactionId;
    private BigDecimal transactionAmount;
    private String customerName;
    private String customerId;
    private String accountNumber;
    private RiskLevel riskLevel;
    private AlertStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private String alertReason;
    private String aiSummary;
    private BigDecimal riskScore;
    private BigDecimal confidenceScore;
    private String assignedAnalyst;
    private boolean autoResolved;

    public String getRiskBadgeClass() {
        if (riskLevel == null) return "secondary";
        return switch (riskLevel) {
            case LOW -> "success";
            case MEDIUM -> "warning";
            case HIGH -> "danger";
            case CRITICAL -> "dark";
        };
    }

    public String getStatusBadgeClass() {
        if (status == null) return "secondary";
        return switch (status) {
            case RESOLVED, FALSE_POSITIVE -> "success";
            case OPEN -> "danger";
            case INVESTIGATING -> "warning";
            case ESCALATED -> "dark";
            case CONFIRMED_FRAUD -> "danger";
        };
    }
}
