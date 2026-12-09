package com.banking.model;

public enum AccountType {
    SAVINGS("Savings"),
    CURRENT("Current");

    private final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static AccountType fromInput(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Invalid account type. Enter 1 (Savings) or 2 (Current).");
        }

        String value = input.trim();
        if ("1".equals(value) || SAVINGS.name().equalsIgnoreCase(value)
                || SAVINGS.displayName.equalsIgnoreCase(value)) {
            return SAVINGS;
        }
        if ("2".equals(value) || CURRENT.name().equalsIgnoreCase(value)
                || CURRENT.displayName.equalsIgnoreCase(value)) {
            return CURRENT;
        }
        throw new IllegalArgumentException("Invalid account type. Enter 1 (Savings) or 2 (Current).");
    }
}
