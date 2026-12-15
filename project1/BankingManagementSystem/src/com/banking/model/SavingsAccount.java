package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import java.time.LocalDate;

public class SavingsAccount extends Account {
    public static final double MINIMUM_BALANCE = 100.00;

	public SavingsAccount(long accountNumber, int customerId, double balance, LocalDate createdDate) {
        super(accountNumber, customerId, "Savings", balance, createdDate);
    }
	
	@Override
    public void validateWithdrawal(double amount) throws InsufficientBalanceException {
        if (getBalance() - amount < MINIMUM_BALANCE) {
            throw new InsufficientBalanceException(
                String.format("Insufficient balance in Savings account. A minimum balance of $%.2f must be maintained. Available: $%.2f, Requested: $%.2f",
                        MINIMUM_BALANCE, getBalance(), amount));
        }
    }
}