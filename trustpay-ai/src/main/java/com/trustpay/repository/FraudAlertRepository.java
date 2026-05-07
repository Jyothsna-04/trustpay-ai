package com.trustpay.repository;

import com.trustpay.enums.AlertStatus;
import com.trustpay.enums.RiskLevel;
import com.trustpay.model.FraudAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {

    Optional<FraudAlert> findByAlertId(String alertId);

    List<FraudAlert> findByStatus(AlertStatus status);

    List<FraudAlert> findByRiskLevel(RiskLevel riskLevel);

    Page<FraudAlert> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<FraudAlert> findByCustomerId(Long customerId);

    @Query("SELECT f FROM FraudAlert f WHERE f.status = 'OPEN' OR f.status = 'INVESTIGATING' ORDER BY f.riskLevel DESC, f.createdAt DESC")
    List<FraudAlert> findActiveAlerts();

    @Query("SELECT COUNT(f) FROM FraudAlert f WHERE f.status = 'OPEN'")
    long countOpenAlerts();

    @Query("SELECT COUNT(f) FROM FraudAlert f WHERE f.createdAt >= :since")
    long countAlertsSince(@Param("since") LocalDateTime since);

    @Query("SELECT f.riskLevel, COUNT(f) FROM FraudAlert f GROUP BY f.riskLevel")
    List<Object[]> countByRiskLevel();

    @Query("SELECT f FROM FraudAlert f WHERE f.createdAt BETWEEN :start AND :end ORDER BY f.createdAt DESC")
    List<FraudAlert> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
