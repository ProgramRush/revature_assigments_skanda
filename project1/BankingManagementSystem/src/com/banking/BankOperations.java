package com.banking;

import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import java.util.List;

public interface BankOperations {
	Customer createCustomer(String name, String email, String phone);
	Customer getCustomerDetails(int customerId) throws InvalidAccountException;
    List<Account> getCustomerAccounts(int customerId);
    Account createBankAccount(int customerId, String accountType) throws InvalidAccountException;
}
