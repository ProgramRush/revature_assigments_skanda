package com.banking.model;

public class TransactionSummary {
	private final long totalTransactions;
    private final double totalCredits;
    private final double totalDebits;
    private final double largestTransaction;

    public TransactionSummary(long totalTransactions, double totalCredits, double totalDebits, double largestTransaction) {
        this.totalTransactions = totalTransactions;
        this.totalCredits = totalCredits;
        this.totalDebits = totalDebits;
        this.largestTransaction = largestTransaction;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public double getTotalCredits() {
        return totalCredits;
    }

    public double getTotalDebits() {
        return totalDebits;
    }

    public double getNetFlow() {
        return totalCredits - totalDebits;
    }

    public double getLargestTransaction() {
        return largestTransaction;
    }

    @Override
    public String toString() {
        return String.format(
                "Total Txns: %d | Total Credits: $%.2f | Total Debits: $%.2f | Net Flow: $%.2f | Largest Txn: $%.2f",
                totalTransactions, totalCredits, totalDebits, getNetFlow(), largestTransaction
        );
    }
}
