package com.trustpay.enums;

public enum RiskLevel {
    LOW("Low", "success"),
    MEDIUM("Medium", "warning"),
    HIGH("High", "danger"),
    CRITICAL("Critical", "dark");

    private final String displayName;
    private final String badgeClass;

    RiskLevel(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
