package com.trustpay.dto;

import com.trustpay.enums.RiskLevel;
import com.trustpay.enums.TransactionStatus;
import com.trustpay.enums.TransactionType;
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
public class TransactionDTO {

    private String transactionId;
    private TransactionType type;
    private TransactionStatus status;
    private BigDecimal amount;
    private String currency;
    private LocalDateTime timestamp;
    private String description;
    private String merchantName;
    private String merchantCategory;
    private String location;
    private String sourceAccountNumber;
    private String customerName;
    private String customerId;
    private String destinationAccountNumber;

    // AI Analysis
    private BigDecimal riskScore;
    private RiskLevel riskLevel;
    private BigDecimal aiConfidenceScore;
    private String aiExplanation;
    private String triggeredRules;
    private boolean flaggedForFraud;
    private boolean isAnomalous;

    // Display helpers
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
            case COMPLETED, APPROVED -> "success";
            case PENDING, UNDER_REVIEW -> "warning";
            case FLAGGED -> "danger";
            case BLOCKED, DECLINED -> "dark";
        };
    }
}
