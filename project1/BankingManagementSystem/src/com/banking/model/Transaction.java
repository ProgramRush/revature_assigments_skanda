package com.banking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
	private int transactionId;
    private long accountNumber;
    private String transactionType;
    private double amount;
    private String transactionReference;
    private LocalDateTime transactionDate;
    
    public Transaction(int transactionId, long accountNumber, String transactionType,
            double amount, String transactionReference, LocalDateTime transactionDate) {
		this.transactionId = transactionId;
		this.accountNumber = accountNumber;
		this.transactionType = transactionType;
		this.amount = amount;
		this.transactionReference = transactionReference;
		this.transactionDate = transactionDate;
    }
    
    public int getTransactionId() { return transactionId; }
    public long getAccountNumber() { return accountNumber; }
    public String getTransactionType() { return transactionType; }
    public double getAmount() { return amount; }
    public String getTransactionReference() { return transactionReference; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    
    @Override
    public String toString() {
        String dateStr = transactionDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String refStr = (transactionReference != null) ? transactionReference : "-";
        return String.format("%-20s | %-16s | Rs. %10.2f | Ref: %s",
                dateStr, transactionType, amount, refStr);
    }
}
