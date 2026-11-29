package com.banking.utility;

import java.util.Random;
import java.util.UUID;

public class AccountNumberGenerator {
	private static final Random RANDOM = new Random();
	
	public static int generateCustomerId() {
		return 100000 + RANDOM.nextInt(900000);
	}
	
	public static long generateAccountNumber() {
        return 1000000000L + (long) (RANDOM.nextDouble() * 9000000000L);
    }
	
	public static String generateTransferReference() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
