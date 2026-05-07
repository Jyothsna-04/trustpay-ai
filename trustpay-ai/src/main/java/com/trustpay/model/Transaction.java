package com.trustpay.model;

import com.trustpay.enums.RiskLevel;
import com.trustpay.enums.TransactionStatus;
import com.trustpay.enums.TransactionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_txn_timestamp", columnList = "timestamp"),
        @Index(name = "idx_txn_status", columnList = "status"),
        @Index(name = "idx_txn_source_account", columnList = "source_account_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionStatus status;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(length = 5)
    private String currency;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(length = 200)
    private String description;

    @Column(length = 100)
    private String merchantName;

    @Column(length = 50)
    private String merchantCategory;

    @Column(length = 100)
    private String location;

    @Column(length = 50)
    private String ipAddress;

    @Column(length = 100)
    private String deviceId;

    // AI Fraud Analysis Fields
    @Column(precision = 5, scale = 2)
    private BigDecimal riskScore;         // 0.00 - 100.00

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RiskLevel riskLevel;

    @Column(precision = 5, scale = 4)
    private BigDecimal aiConfidenceScore; // 0.0000 - 1.0000

    @Column(columnDefinition = "TEXT")
    private String aiExplanation;

    @Column(columnDefinition = "TEXT")
    private String triggeredRules;

    @Column
    private boolean flaggedForFraud;

    @Column
    private boolean isAnomalous;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_account_id")
    private Account sourceAccount;

    @Column(length = 20)
    private String destinationAccountNumber;

    @Column(length = 100)
    private String destinationBank;
}
