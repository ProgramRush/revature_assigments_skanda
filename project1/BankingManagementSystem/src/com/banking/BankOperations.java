package com.banking;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionSummary;

import java.util.List;
import java.sql.SQLException;

public interface BankOperations {
	Customer createCustomer(String name, String email, String phone) throws SQLException;
	Customer getCustomerDetails(int customerId) throws SQLException, InvalidAccountException;
	List<Account> getCustomerAccounts(int customerId) throws SQLException;
    Account createBankAccount(int customerId, String accountType) throws SQLException, InvalidAccountException;
    Account getAccount(long accountNumber) throws SQLException, InvalidAccountException;
    
    double deposit(long accountNumber, double amount) throws SQLException, InvalidAccountException;
    double withdraw(long accountNumber, double amount) throws SQLException, InvalidAccountException, InsufficientBalanceException;
    double checkBalance(long accountNumber) throws SQLException, InvalidAccountException;
    String transferFunds(long fromAccountNumber, long toAccountNumber, double amount)
            throws SQLException, InvalidAccountException, InsufficientBalanceException;
    List<Transaction> getTransactionHistory(long accountNumber) throws SQLException, InvalidAccountException;
	
    TransactionSummary generateTransactionSummary(List<Transaction> transactions);
}
