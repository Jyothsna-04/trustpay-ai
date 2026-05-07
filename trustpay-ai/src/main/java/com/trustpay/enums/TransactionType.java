package com.trustpay.enums;

public enum TransactionType {
    TRANSFER("Transfer"),
    WITHDRAWAL("Withdrawal"),
    DEPOSIT("Deposit"),
    PAYMENT("Payment"),
    PURCHASE("Purchase"),
    WIRE_TRANSFER("Wire Transfer"),
    ATM_WITHDRAWAL("ATM Withdrawal"),
    ONLINE_PAYMENT("Online Payment"),
    REFUND("Refund"),
    INTERNAL_TRANSFER("Internal Transfer");

    private final String displayName;

    TransactionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
