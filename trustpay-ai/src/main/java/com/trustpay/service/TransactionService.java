package com.trustpay.service;

import com.trustpay.dto.TransactionDTO;
import com.trustpay.enums.TransactionStatus;
import com.trustpay.model.Account;
import com.trustpay.model.Transaction;
import com.trustpay.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository  transactionRepository;
    private final FraudDetectionService  fraudDetectionService;
    private final AuditService           auditService;

    /**
     * Submit a new transaction through the full AI fraud analysis pipeline.
     */
    @Transactional
    public Transaction submitTransaction(Transaction transaction) {
        transaction.setStatus(TransactionStatus.PENDING);
        // Run through full AI analysis
        Transaction analyzed = fraudDetectionService.analyzeTransaction(transaction);
        if (analyzed.getStatus() == TransactionStatus.PENDING) {
            analyzed.setStatus(TransactionStatus.COMPLETED);
            transactionRepository.save(analyzed);
        }
        auditService.log("TRANSACTION_SUBMITTED", "TRANSACTION",
                analyzed.getTransactionId(), "SYSTEM",
                "Transaction processed: " + analyzed.getTransactionId(), "INFO");
        return analyzed;
    }

    @SuppressWarnings("null")
    public Page<TransactionDTO> getAllTransactions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Transaction> txnPage = transactionRepository.findAllByOrderByTimestampDesc(pageable);
        List<TransactionDTO> dtos = txnPage.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(dtos, pageable, txnPage.getTotalElements());
    }

    public List<TransactionDTO> getFlaggedTransactions() {
        return transactionRepository.findByFlaggedForFraudTrue()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<TransactionDTO> getHighRiskTransactions() {
        return transactionRepository.findHighRiskTransactions(BigDecimal.valueOf(75.0))
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<TransactionDTO> getLatestTransactions(int count) {
        return transactionRepository.findLatestTransactions(PageRequest.of(0, count))
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Optional<TransactionDTO> findByTransactionId(String txnId) {
        return transactionRepository.findByTransactionId(txnId).map(this::toDTO);
    }

    // ── Analytics ─────────────────────────────────────────────────────────────

    public long countFlagged() {
        return transactionRepository.countFlaggedTransactions();
    }

    public long countAnomalous() {
        return transactionRepository.countAnomalousTransactions();
    }

    public long countToday() {
        return transactionRepository.countTransactionsSince(
                LocalDateTime.now().toLocalDate().atStartOfDay());
    }

    public BigDecimal volumeToday() {
        BigDecimal vol = transactionRepository.sumTransactionAmountSince(
                LocalDateTime.now().toLocalDate().atStartOfDay());
        return vol != null ? vol : BigDecimal.ZERO;
    }

    public BigDecimal volumeThisMonth() {
        BigDecimal vol = transactionRepository.sumTransactionAmountSince(
                LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay());
        return vol != null ? vol : BigDecimal.ZERO;
    }

    public List<Object[]> getCountByType() {
        return transactionRepository.countByType();
    }

    public List<Object[]> getCountByRiskLevel() {
        return transactionRepository.countByRiskLevel();
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    public TransactionDTO toDTO(Transaction t) {
        String accountNumber = null;
        String customerName  = null;
        String customerId    = null;

        if (t.getSourceAccount() != null) {
            Account acc = t.getSourceAccount();
            accountNumber = acc.getAccountNumber();
            if (acc.getCustomer() != null) {
                customerName = acc.getCustomer().getFullName();
                customerId   = acc.getCustomer().getCustomerId();
            }
        }

        return TransactionDTO.builder()
                .transactionId(t.getTransactionId())
                .type(t.getType())
                .status(t.getStatus())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .timestamp(t.getTimestamp())
                .description(t.getDescription())
                .merchantName(t.getMerchantName())
                .merchantCategory(t.getMerchantCategory())
                .location(t.getLocation())
                .sourceAccountNumber(accountNumber)
                .customerName(customerName)
                .customerId(customerId)
                .destinationAccountNumber(t.getDestinationAccountNumber())
                .riskScore(t.getRiskScore())
                .riskLevel(t.getRiskLevel())
                .aiConfidenceScore(t.getAiConfidenceScore())
                .aiExplanation(t.getAiExplanation())
                .triggeredRules(t.getTriggeredRules())
                .flaggedForFraud(t.isFlaggedForFraud())
                .isAnomalous(t.isAnomalous())
                .build();
    }
}
