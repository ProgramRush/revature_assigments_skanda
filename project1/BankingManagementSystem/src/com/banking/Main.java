package com.banking;

import com.banking.exception.InsufficientBalanceException;

import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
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
			int choice = InputUtility.readInt("Enter your choice: ");
			
			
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
	                System.out.println("[Stub] Deposit Money selected.");
	                break;
				case 5:
	                System.out.println("[Stub] Withdraw Money selected.");
	                break;
				case 6:
	                System.out.println("[Stub] Check Account Balance selected.");
	                break;
				case 7:
	                System.out.println("[Stub] Transfer Money selected.");
	                break;
				case 8:
	                System.out.println("[Stub] View Transaction History selected.");
	                break;
				case 9:
	                running = false;
	                System.out.println("Exiting Banking Management System. Goodbye!");
	                break;
				default:
	                System.out.println("Invalid choice. Please select an option between 1 and 9.");
	                
				}
			} catch (InvalidAccountException | IllegalArgumentException e) {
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
        String email = InputUtility.readString("Enter email: ");
        String phone = InputUtility.readString("Enter phone number: ");
        
        Customer customer = bankOps.createCustomer(name, email, phone);
        System.out.println("Customer created successfully! Generated Customer ID: " + customer.getCustomerId());
	}
	
	private static void handleCreateAccount() throws SQLException, InvalidAccountException {
		int customerId = InputUtility.readInt("Enter Customer ID: ");
        String type = InputUtility.readString("Enter Account Type (1-Savings, 2-Current): ");
        
        Account account = bankOps.createBankAccount(customerId, type);
        System.out.println("Bank account created successfully!");
        System.out.println(account);
	}
	
	private static void handleViewCustomerDetails() throws SQLException, InvalidAccountException {
		int customerId = InputUtility.readInt("Enter Customer ID: ");
		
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
	
	

}
