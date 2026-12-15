package com.banking.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTypeTest {

    @Test
    void acceptsSupportedSavingsInputs() {
        assertEquals(AccountType.SAVINGS, AccountType.fromInput("1"));
        assertEquals(AccountType.SAVINGS, AccountType.fromInput("Savings"));
        assertEquals(AccountType.SAVINGS, AccountType.fromInput(" SAVINGS "));
    }

    @Test
    void acceptsSupportedCurrentInputs() {
        assertEquals(AccountType.CURRENT, AccountType.fromInput("2"));
        assertEquals(AccountType.CURRENT, AccountType.fromInput("Current"));
    }

    @Test
    void rejectsNullEmptyOrInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> AccountType.fromInput(null));
        assertThrows(IllegalArgumentException.class, () -> AccountType.fromInput("  "));
        assertThrows(IllegalArgumentException.class, () -> AccountType.fromInput("Crypto"));
    }
}
