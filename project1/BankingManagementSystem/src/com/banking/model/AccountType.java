package com.banking.model;

import java.util.logging.Logger;

public enum AccountType {
    SAVINGS("Savings"),
    CURRENT("Current");

    private final String displayName;
    private static final Logger LOGGER = Logger.getLogger(AccountType.class.getName());

    AccountType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static AccountType fromInput(String input) {
        if (input == null) {
            LOGGER.warning("Account type input was null");
            throw invalidAccountType();
        }

        String value = input.trim();
        if (value.isEmpty()) {
            LOGGER.warning("Account type input was empty");
            throw invalidAccountType();
        }

        if ("1".equals(value) || SAVINGS.name().equalsIgnoreCase(value)
                || SAVINGS.displayName.equalsIgnoreCase(value)) {
            LOGGER.fine("Validated account type: Savings");
            return SAVINGS;
        }
        if ("2".equals(value) || CURRENT.name().equalsIgnoreCase(value)
                || CURRENT.displayName.equalsIgnoreCase(value)) {
            LOGGER.fine("Validated account type: Current");
            return CURRENT;
        }

        LOGGER.warning("Invalid account type input: " + value);
        throw invalidAccountType();
    }

    private static IllegalArgumentException invalidAccountType() {
        return new IllegalArgumentException("Invalid account type. Enter 1 (Savings) or 2 (Current).");
    }
}