package com.trustpay.repository;

import com.trustpay.enums.RiskLevel;
import com.trustpay.enums.TransactionStatus;
import com.trustpay.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionId(String transactionId);

    Page<Transaction> findAllByOrderByTimestampDesc(Pageable pageable);

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findByFlaggedForFraudTrue();

    List<Transaction> findByRiskLevel(RiskLevel riskLevel);

    List<Transaction> findBySourceAccountId(Long accountId);

    @Query("SELECT t FROM Transaction t WHERE t.timestamp BETWEEN :start AND :end ORDER BY t.timestamp DESC")
    List<Transaction> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t FROM Transaction t WHERE t.sourceAccount.id = :accountId AND t.timestamp >= :since")
    List<Transaction> findRecentByAccount(@Param("accountId") Long accountId, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.flaggedForFraud = true")
    long countFlaggedTransactions();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.timestamp >= :since")
    long countTransactionsSince(@Param("since") LocalDateTime since);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.timestamp >= :since AND t.status = 'COMPLETED'")
    BigDecimal sumTransactionAmountSince(@Param("since") LocalDateTime since);

    @Query("SELECT t FROM Transaction t WHERE t.riskScore >= :threshold ORDER BY t.riskScore DESC")
    List<Transaction> findHighRiskTransactions(@Param("threshold") BigDecimal threshold);

    @Query("SELECT t FROM Transaction t WHERE t.sourceAccount.id = :accountId AND t.timestamp >= :since ORDER BY t.timestamp DESC")
    List<Transaction> findByAccountAndTimeWindow(@Param("accountId") Long accountId, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.isAnomalous = true")
    long countAnomalousTransactions();

    @Query("SELECT t.type, COUNT(t) FROM Transaction t GROUP BY t.type")
    List<Object[]> countByType();

    @Query("SELECT t.riskLevel, COUNT(t) FROM Transaction t WHERE t.riskLevel IS NOT NULL GROUP BY t.riskLevel")
    List<Object[]> countByRiskLevel();

    @Query("SELECT t FROM Transaction t ORDER BY t.timestamp DESC")
    List<Transaction> findLatestTransactions(Pageable pageable);
}
