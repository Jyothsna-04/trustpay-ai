package com.trustpay.controller;

import com.trustpay.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.*;

/**
 * REST controller providing JSON data for Chart.js analytics charts.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final TransactionService transactionService;

    @GetMapping("/risk-distribution")
    public ResponseEntity<Map<String, Object>> riskDistribution() {
        List<Object[]> data = transactionService.getCountByRiskLevel();
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("LOW", 0L);
        counts.put("MEDIUM", 0L);
        counts.put("HIGH", 0L);
        counts.put("CRITICAL", 0L);
        for (Object[] row : data) {
            counts.put(row[0].toString(), (Long) row[1]);
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("labels", List.copyOf(counts.keySet()));
        response.put("values", List.copyOf(counts.values()));
        response.put("colors", List.of("#10b981", "#f59e0b", "#ef4444", "#7c3aed"));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transaction-types")
    public ResponseEntity<Map<String, Object>> transactionTypes() {
        List<Object[]> data = transactionService.getCountByType();
        List<String> labels = new ArrayList<>();
        List<Long>   values = new ArrayList<>();
        for (Object[] row : data) {
            labels.add(row[0].toString().replace('_', ' '));
            values.add((Long) row[1]);
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("labels", labels);
        response.put("values", values);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("totalTransactions", transactionService.getAllTransactions(0, Integer.MAX_VALUE).getTotalElements());
        response.put("flagged",           transactionService.countFlagged());
        response.put("anomalous",         transactionService.countAnomalous());
        response.put("volumeToday",       transactionService.volumeToday());
        response.put("volumeMonth",       transactionService.volumeThisMonth());
        return ResponseEntity.ok(response);
    }
}
