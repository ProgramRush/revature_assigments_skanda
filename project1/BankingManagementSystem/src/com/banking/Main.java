package com.banking;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

public class Main {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		boolean running = true;
		
		while (running) {
			printMenu();
			int choice = InputUtility.readInt("Enter your choice: ");
			
			switch (choice) {
			case 1:
				System.out.println("[Stub] Create Customer selected.");
                break;
			case 2:
				System.out.println("[Stub] Create Bank Account selected.");
                break;
			case 3:
                System.out.println("[Stub] View Customer Details selected.");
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

}
