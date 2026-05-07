package com.trustpay.service;

import com.trustpay.model.AuditLog;
import com.trustpay.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    @SuppressWarnings("null")
    public AuditLog log(String action, String entityType, String entityId,
                        String performedBy, String description, String severity) {
        AuditLog auditLog = AuditLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .timestamp(LocalDateTime.now())
                .performedBy(performedBy)
                .description(description)
                .severity(severity)
                .build();

        AuditLog saved = auditLogRepository.save(auditLog);
        log.info("[AUDIT] {} | {} | {} | {}", severity, action, entityType, entityId);
        return saved;
    }

    @Transactional
    @SuppressWarnings("null")
    public AuditLog logWithMetadata(String action, String entityType, String entityId,
                                    String performedBy, String description,
                                    String severity, String metadata) {
        AuditLog auditLog = AuditLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .timestamp(LocalDateTime.now())
                .performedBy(performedBy)
                .description(description)
                .severity(severity)
                .metadata(metadata)
                .build();

        return auditLogRepository.save(auditLog);
    }

    @Transactional
    public void logTransactionFlagged(String transactionId, double riskScore) {
        log("TRANSACTION_FLAGGED", "TRANSACTION", transactionId,
                "AI_ENGINE",
                String.format("Transaction flagged with risk score %.2f", riskScore),
                "WARNING");
    }

    @Transactional
    public void logAlertCreated(String alertId, String transactionId) {
        log("ALERT_CREATED", "ALERT", alertId,
                "FRAUD_DETECTION_ENGINE",
                "Fraud alert created for transaction: " + transactionId,
                "WARNING");
    }

    @Transactional
    public void logRuleTriggered(String ruleName, String transactionId) {
        log("RULE_TRIGGERED", "TRANSACTION", transactionId,
                "RULE_ENGINE",
                "Rule triggered: " + ruleName,
                "INFO");
    }

    @Transactional
    public void logSystemEvent(String description, String severity) {
        log("SYSTEM_EVENT", "SYSTEM", "N/A", "SYSTEM", description, severity);
    }

    public Page<AuditLog> getAllLogs(int page, int size) {
        return auditLogRepository.findAllByOrderByTimestampDesc(PageRequest.of(page, size));
    }

    public List<AuditLog> getLatestLogs(int count) {
        return auditLogRepository.findLatestLogs(PageRequest.of(0, count));
    }

    public List<AuditLog> getLogsByEntity(String entityType, String entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    public long countCriticalEventsToday() {
        return auditLogRepository.countCriticalEventsSince(LocalDateTime.now().toLocalDate().atStartOfDay());
    }
}
