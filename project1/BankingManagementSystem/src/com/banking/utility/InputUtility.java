package com.banking.utility;

import java.util.Scanner;

public class InputUtility {
	private static final Scanner SCANNER = new Scanner(System.in);
	
	public static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }
	
	public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = SCANNER.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Input cannot be empty. Please try again.");
                    continue;
                }
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please enter a whole number.");
            }
        }
    }

    public static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than zero.");
        }
    }
	
	public static long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = SCANNER.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Input cannot be empty. Please try again.");
                    continue;
                }
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid whole number.");
            }
        }
    }

    public static long readPositiveLong(String prompt) {
        while (true) {
            long value = readLong(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than zero.");
        }
    }
	
	public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = SCANNER.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Input cannot be empty. Please try again.");
                    continue;
                }
                double value = Double.parseDouble(input);
                if (!Double.isFinite(value)) {
                    System.out.println("Invalid amount. Please enter a finite numeric value.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a numeric value.");
            }
        }
    }

    public static double readPositiveDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Amount must be greater than $0.00.");
        }
    }

    public static String readEmail(String prompt) {
        while (true) {
            String value = readString(prompt);
            if (value.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") && value.length() <= 100) {
                return value;
            }
            System.out.println("Invalid email address. Please try again.");
        }
    }

    public static String readPhone(String prompt) {
        while (true) {
            String value = readString(prompt);
            int digits = value.replaceAll("[^0-9]", "").length();
            if (value.length() <= 20 && value.matches("^[+()0-9 .-]+$") && digits >= 7 && digits <= 15) {
                return value;
            }
            System.out.println("Invalid phone number. Enter 7 to 15 digits using numbers and +, -, (, or ).");
        }
    }

    public static String readAccountType(String prompt) {
        while (true) {
            String value = readString(prompt);
            if ("1".equals(value) || "2".equals(value)
                    || "Savings".equalsIgnoreCase(value) || "Current".equalsIgnoreCase(value)) {
                return value;
            }
            System.out.println("Invalid account type. Enter 1 (Savings) or 2 (Current).");
        }
    }

	public static void closeScanner() {
        SCANNER.close();
    }
}