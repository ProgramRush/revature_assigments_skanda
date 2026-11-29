package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import java.time.LocalDate;

public class SavingsAccount extends Account {
	public SavingsAccount(long accountNumber, int customerId, double balance, LocalDate createdDate) {
        super(accountNumber, customerId, "Savings", balance, createdDate);
    }
	
	@Override
    public void validateWithdrawal(double amount) throws InsufficientBalanceException {
        if (amount > getBalance()) {
            throw new InsufficientBalanceException(
                String.format("Insufficient balance in Savings account. Available: Rs. %.2f, Requested: Rs. %.2f",
                        getBalance(), amount));
        }
    }
}
