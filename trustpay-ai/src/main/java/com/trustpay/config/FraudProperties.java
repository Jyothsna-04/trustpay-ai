package com.trustpay.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Binds all trustpay.fraud.* properties from application.properties.
 * Eliminates "unknown property" IDE warnings.
 */
@Configuration
@ConfigurationProperties(prefix = "trustpay.fraud")
public class FraudProperties {

    private double highRiskThreshold     = 75.0;
    private double mediumRiskThreshold   = 40.0;
    private int    velocityWindowMinutes = 60;
    private int    maxTransactionsPerHour = 10;
    private double largeTransactionThreshold = 10000.00;
    private double aiConfidenceBase      = 0.85;

    // ── Getters & Setters ─────────────────────────────────────

    public double getHighRiskThreshold()           { return highRiskThreshold; }
    public void   setHighRiskThreshold(double v)   { this.highRiskThreshold = v; }

    public double getMediumRiskThreshold()         { return mediumRiskThreshold; }
    public void   setMediumRiskThreshold(double v) { this.mediumRiskThreshold = v; }

    public int  getVelocityWindowMinutes()         { return velocityWindowMinutes; }
    public void setVelocityWindowMinutes(int v)    { this.velocityWindowMinutes = v; }

    public int  getMaxTransactionsPerHour()        { return maxTransactionsPerHour; }
    public void setMaxTransactionsPerHour(int v)   { this.maxTransactionsPerHour = v; }

    public double getLargeTransactionThreshold()         { return largeTransactionThreshold; }
    public void   setLargeTransactionThreshold(double v) { this.largeTransactionThreshold = v; }

    public double getAiConfidenceBase()            { return aiConfidenceBase; }
    public void   setAiConfidenceBase(double v)    { this.aiConfidenceBase = v; }
}
