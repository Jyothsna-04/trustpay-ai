package com.trustpay.enums;

public enum TransactionStatus {
    PENDING("Pending"),
    COMPLETED("Completed"),
    FLAGGED("Flagged"),
    BLOCKED("Blocked"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    DECLINED("Declined");

    private final String displayName;

    TransactionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
