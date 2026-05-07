package com.trustpay.enums;

public enum AlertStatus {
    OPEN("Open"),
    INVESTIGATING("Investigating"),
    CONFIRMED_FRAUD("Confirmed Fraud"),
    FALSE_POSITIVE("False Positive"),
    RESOLVED("Resolved"),
    ESCALATED("Escalated");

    private final String displayName;

    AlertStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
