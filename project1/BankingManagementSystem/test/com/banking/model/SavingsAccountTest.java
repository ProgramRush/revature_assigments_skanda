package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SavingsAccountTest {

    @Test
    @DisplayName("Savings account allows withdrawal that leaves exactly $100")
    void allowsMinimumBalance() {
        SavingsAccount account = new SavingsAccount(1000000001L, 123456, 250.00, LocalDate.now());

        assertDoesNotThrow(() -> account.validateWithdrawal(150.00));
    }

    @Test
    @DisplayName("Savings account rejects withdrawal below the $100 minimum")
    void rejectsBelowMinimumBalance() {
        SavingsAccount account = new SavingsAccount(1000000001L, 123456, 250.00, LocalDate.now());

        InsufficientBalanceException exception = assertThrows(
                InsufficientBalanceException.class,
                () -> account.validateWithdrawal(150.01));

        assertTrue(exception.getMessage().contains("minimum balance"));
    }
}
