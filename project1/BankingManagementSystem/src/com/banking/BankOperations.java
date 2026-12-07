package com.banking;

import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import java.util.List;
import java.sql.SQLException;

public interface BankOperations {
	Customer createCustomer(String name, String email, String phone) throws SQLException;
	Customer getCustomerDetails(int customerId) throws SQLException, InvalidAccountException;
	List<Account> getCustomerAccounts(int customerId) throws SQLException;
    Account createBankAccount(int customerId, String accountType) throws SQLException, InvalidAccountException;
    Account getAccount(long accountNumber) throws SQLException, InvalidAccountException;
}
