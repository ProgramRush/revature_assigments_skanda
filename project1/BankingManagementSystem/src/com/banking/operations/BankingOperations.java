package com.banking.operations;

import com.banking.BankOperations;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.utility.AccountNumberGenerator;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class BankingOperations implements BankOperations {
	private final Map<Integer, Customer> customers = new HashMap<>();
	private final Map<Long, Account> accounts = new HashMap<>();
	@Override
    public Customer createCustomer(String name, String email, String phone) {
		boolean emailExists = customers.values().stream().anyMatch(c -> c.getEmail().equalsIgnoreCase(email));
		if (emailExists) {
            throw new IllegalArgumentException("A customer with email '" + email + "' already exists.");
        }
		
		int customerId;
        do {
            customerId = AccountNumberGenerator.generateCustomerId();
        } while (customers.containsKey(customerId));
        
        Customer customer = new Customer(customerId, name, email, phone);
        customers.put(customerId, customer);
		return customer;
	}
	
	public Customer getCustomerDetails(int customerId) throws InvalidAccountException {
		Customer customer = customers.get(customerId);
		if (customer == null) {
            throw new InvalidAccountException("Customer ID " + customerId + " not found.");
        }
		return customer;
	}
	
	@Override
    public List<Account> getCustomerAccounts(int customerId) {
		return accounts.values().stream().filter(acc -> acc.getCustomerId() == customerId).collect(Collectors.toList());
	}
	
	@Override
    public Account createBankAccount(int customerId, String accountType) throws InvalidAccountException {
		getCustomerDetails(customerId);
		long accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generateAccountNumber();
        } while (accounts.containsKey(accountNumber));
        
        Account account;
        if ("Savings".equalsIgnoreCase(accountType) || "1".equals(accountType)) {
            account = new SavingsAccount(accountNumber, customerId, 0.00, LocalDate.now());
        }
        else if ("Current".equalsIgnoreCase(accountType) || "2".equals(accountType)) {
            account = new CurrentAccount(accountNumber, customerId, 0.00, LocalDate.now());
        }
        else {
            throw new IllegalArgumentException("Invalid account type. Enter 1 (Savings) or 2 (Current).");
        }
        
        accounts.put(accountNumber, account);
		return account;
	}
	
}
