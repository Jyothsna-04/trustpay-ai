package com.trustpay.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_timestamp", columnList = "timestamp"),
        @Index(name = "idx_audit_entity", columnList = "entityType")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String action;           // TRANSACTION_FLAGGED, ALERT_CREATED, RULE_TRIGGERED, etc.

    @Column(nullable = false, length = 50)
    private String entityType;       // TRANSACTION, ACCOUNT, CUSTOMER, ALERT

    @Column(length = 50)
    private String entityId;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(length = 100)
    private String performedBy;      // SYSTEM, ANALYST, ADMIN

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String metadata;         // JSON string for extra details

    @Column(length = 20)
    private String severity;         // INFO, WARNING, ERROR, CRITICAL

    @Column(length = 50)
    private String ipAddress;

    @Column(length = 100)
    private String sessionId;
}
