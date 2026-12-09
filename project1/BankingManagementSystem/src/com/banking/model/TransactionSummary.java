package com.banking.model;

import java.util.List;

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

    public static TransactionSummary from(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return new TransactionSummary(0, 0.0, 0.0, 0.0);
        }

        double totalCredits = transactions.stream()
                .filter(t -> "DEPOSIT".equalsIgnoreCase(t.getTransactionType())
                        || "TRANSFER_CREDIT".equalsIgnoreCase(t.getTransactionType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalDebits = transactions.stream()
                .filter(t -> "WITHDRAWAL".equalsIgnoreCase(t.getTransactionType())
                        || "TRANSFER_DEBIT".equalsIgnoreCase(t.getTransactionType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double maxTransaction = transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .max()
                .orElse(0.0);

        return new TransactionSummary(transactions.size(), totalCredits,
                totalDebits, maxTransaction);
    }

    @Override
    public String toString() {
        return String.format(
                "Total Txns: %d | Total Credits: $%.2f | Total Debits: $%.2f | Net Flow: $%.2f | Largest Txn: $%.2f",
                totalTransactions, totalCredits, totalDebits, getNetFlow(), largestTransaction
        );
    }
}