package com.banking;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionSummary;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

import java.util.List;
import java.sql.SQLException;

public class Main {
	private static final BankOperations bankOps = new BankingOperations();

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		boolean running = true;
		
		while (running) {
			printMenu();
			int choice = InputUtility.readPositiveInt("Enter your choice: ");
			
			
			try {
				switch (choice) {
				case 1:
					handleCreateCustomer();
	                break;
				case 2:
					handleCreateAccount();
	                break;
				case 3:
					handleViewCustomerDetails();
	                break;
				case 4:
					handleDeposit();
	                break;
				case 5:
					handleWithdraw();
	                break;
				case 6:
					handleCheckBalance();
	                break;
				case 7:
					handleTransfer();
	                break;
				case 8:
					handleTransactionHistory();
	                break;
				case 9:
	                running = false;
	                System.out.println("Exiting Banking Management System. Goodbye!");
	                break;
				default:
	                System.out.println("Invalid choice. Please select an option between 1 and 9.");
	                
				}
			} catch (InvalidAccountException | InsufficientBalanceException | IllegalArgumentException e) {
				System.out.println("Operation failed: " + e.getMessage());
			} catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
		}
		
		InputUtility.closeScanner();
	}
	
	private static void printMenu() {
        System.out.println("\n====================================");
        System.out.println("       BANKING MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1. Create Customer");
        System.out.println("2. Create Bank Account");
        System.out.println("3. View Customer Details");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Check Account Balance");
        System.out.println("7. Transfer Money");
        System.out.println("8. View Transaction History");
        System.out.println("9. Exit");
        System.out.println();
    }
	
	private static void handleCreateCustomer() throws SQLException {
		String name = InputUtility.readString("Enter customer name: ");
        String email = InputUtility.readEmail("Enter email: ");
        String phone = InputUtility.readPhone("Enter phone number: ");
        
        Customer customer = bankOps.createCustomer(name, email, phone);
        System.out.println("Customer created successfully! Generated Customer ID: " + customer.getCustomerId());
	}
	
	private static void handleCreateAccount() throws SQLException, InvalidAccountException {
		int customerId = InputUtility.readPositiveInt("Enter Customer ID: ");
        String type = InputUtility.readAccountType("Enter Account Type (1-Savings, 2-Current): ");
        
        Account account = bankOps.createBankAccount(customerId, type);
        System.out.println("Bank account created successfully!");
        System.out.println(account);
	}
	
	private static void handleViewCustomerDetails() throws SQLException, InvalidAccountException {
		int customerId = InputUtility.readPositiveInt("Enter Customer ID: ");
		
		Customer customer = bankOps.getCustomerDetails(customerId);
		System.out.println("\n--- Customer Details ---");
		System.out.println(customer);
		
		List<Account> accounts = bankOps.getCustomerAccounts(customerId);
		if (accounts.isEmpty()) {
            System.out.println("No bank accounts linked to this customer.");
        }
		else {
            System.out.println("--- Linked Accounts ---");
            accounts.forEach(System.out::println);
        }
	}
	
	private static void handleDeposit() throws SQLException, InvalidAccountException {
        long accountNumber = InputUtility.readPositiveLong("Enter Account Number: ");
        double amount = InputUtility.readPositiveDouble("Enter Deposit Amount: ");

        double updatedBalance = bankOps.deposit(accountNumber, amount);
        System.out.printf("Deposit successful! Updated Balance: $%.2f%n", updatedBalance);
    }
	
	private static void handleWithdraw() throws SQLException, InvalidAccountException, InsufficientBalanceException {
        long accountNumber = InputUtility.readPositiveLong("Enter Account Number: ");
        double amount = InputUtility.readPositiveDouble("Enter Withdrawal Amount: ");

        double updatedBalance = bankOps.withdraw(accountNumber, amount);
        System.out.printf("Withdrawal successful! Updated Balance: $%.2f%n", updatedBalance);
    }
	
	private static void handleCheckBalance() throws SQLException, InvalidAccountException {
        long accountNumber = InputUtility.readPositiveLong("Enter Account Number: ");
        Account account = bankOps.getAccount(accountNumber);
        System.out.printf("Account %d (%s) Current Balance: $%.2f%n",
                account.getAccountNumber(), account.getAccountType(), account.getBalance());
    }
	
	private static void handleTransfer()
            throws SQLException, InvalidAccountException, InsufficientBalanceException {
        long fromAccount = InputUtility.readPositiveLong("Enter Sender Account Number: ");
        long toAccount = InputUtility.readPositiveLong("Enter Receiver Account Number: ");
        double amount = InputUtility.readPositiveDouble("Enter Transfer Amount: ");

        String reference = bankOps.transferFunds(fromAccount, toAccount, amount);
        System.out.printf("Transfer of $%.2f completed! Reference ID: %s%n", amount, reference);
    }
	
	private static void handleTransactionHistory() throws SQLException, InvalidAccountException {
        long accountNumber = InputUtility.readPositiveLong("Enter Account Number: ");
        List<Transaction> transactions = bankOps.getTransactionHistory(accountNumber);

        System.out.println("\n--- Transaction History for Account " + accountNumber + " ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions recorded for this account.");
            return;
        }

        transactions.forEach(System.out::println);
        
        TransactionSummary summary = bankOps.generateTransactionSummary(transactions);
        System.out.println("\n--- Account Transaction Summary ---");
        System.out.println(summary);
        
	}

}