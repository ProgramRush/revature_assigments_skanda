package com.banking.operations;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionSummary;
import com.banking.utility.AccountNumberGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.sql.*;
import java.sql.Date;



public class BankingOperations implements BankOperations {
	
	@FunctionalInterface
    interface ConnectionSupplier {
        Connection get() throws SQLException;
    }
	
	private final ConnectionSupplier connectionSupplier;
	
	public BankingOperations() {
        this(DBConnection::getConnection);
    }

    BankingOperations(ConnectionSupplier connectionSupplier) {
        this.connectionSupplier = connectionSupplier;
    }
	@Override
    public Customer createCustomer(String name, String email, String phone) throws SQLException {
		if (name == null || name.isBlank() || email == null || email.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Customer name, email, and phone cannot be empty.");
        }
		String insertSql = "INSERT INTO customers (customer_id, customer_name, email, phone) VALUES (?, ?, ?, ?)";

		try (Connection conn = connectionSupplier.get()) {
            int customerId;
            do {
                customerId = AccountNumberGenerator.generateCustomerId();
            } while (existsInTable(conn, "SELECT 1 FROM customers WHERE customer_id = ?", customerId));

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, customerId);
                ps.setString(2, name.trim());
                ps.setString(3, email.trim());
                ps.setString(4, phone.trim());
                ps.executeUpdate();
            }

            return new Customer(customerId, name.trim(), email.trim(), phone.trim());
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("A customer with email '" + email + "' already exists.");
        }
	}
	
	public Customer getCustomerDetails(int customerId) throws SQLException, InvalidAccountException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";

		try (Connection conn = connectionSupplier.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            rs.getString("email"),
                            rs.getString("phone")
                    );
                }
            }
        }
        throw new InvalidAccountException("Customer ID " + customerId + " not found.");
	}
	
	@Override
    public List<Account> getCustomerAccounts(int customerId) throws SQLException {
		String sql = "SELECT account_number, customer_id, account_type, balance, created_date FROM accounts WHERE customer_id = ?";
        List<Account> accountList = new ArrayList<>();

        try (Connection conn = connectionSupplier.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accountList.add(mapRowToAccount(rs));
                }
            }
        }
        return accountList;
	}
	
	@Override
    public Account createBankAccount(int customerId, String accountType) throws SQLException, InvalidAccountException {
		getCustomerDetails(customerId);

        String normalizedType;
        if ("Savings".equalsIgnoreCase(accountType) || "1".equals(accountType)) {
            normalizedType = "Savings";
        } else if ("Current".equalsIgnoreCase(accountType) || "2".equals(accountType)) {
            normalizedType = "Current";
        } else {
            throw new IllegalArgumentException("Invalid account type. Enter 1 (Savings) or 2 (Current).");
        }

        String insertSql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) VALUES (?, ?, ?, ?, ?)";
        LocalDate createdDate = LocalDate.now();

        try (Connection conn = connectionSupplier.get()) {
            long accountNumber;
            do {
                accountNumber = AccountNumberGenerator.generateAccountNumber();
            } while (existsInTable(conn, "SELECT 1 FROM accounts WHERE account_number = ?", accountNumber));

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, accountNumber);
                ps.setInt(2, customerId);
                ps.setString(3, normalizedType);
                ps.setDouble(4, 0.00);
                ps.setDate(5, Date.valueOf(createdDate));
                ps.executeUpdate();
            }

            return "Savings".equals(normalizedType)
                    ? new SavingsAccount(accountNumber, customerId, 0.00, createdDate)
                    : new CurrentAccount(accountNumber, customerId, 0.00, createdDate);
        }
	}
	
	@Override
    public Account getAccount(long accountNumber) throws SQLException, InvalidAccountException {
		String sql = "SELECT account_number, customer_id, account_type, balance, created_date FROM accounts WHERE account_number = ?";

		try (Connection conn = connectionSupplier.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAccount(rs);
                }
            }
        }
        throw new InvalidAccountException("Account number " + accountNumber + " not found.");
	}
	
	@Override
    public double deposit(long accountNumber, double amount) throws SQLException, InvalidAccountException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than $0.00.");
        }

        Account account = getAccount(accountNumber);
        double newBalance = account.getBalance() + amount;

        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        String logSql = "INSERT INTO transactions (account_number, transaction_type, amount, transaction_reference) VALUES (?, ?, ?, ?)";

        try (Connection conn = connectionSupplier.get()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql);
                 PreparedStatement logPs = conn.prepareStatement(logSql)) {

                updatePs.setDouble(1, newBalance);
                updatePs.setLong(2, accountNumber);
                updatePs.executeUpdate();

                logPs.setLong(1, accountNumber);
                logPs.setString(2, "DEPOSIT");
                logPs.setDouble(3, amount);
                logPs.setString(4, AccountNumberGenerator.generateTransferReference());
                logPs.executeUpdate();

                conn.commit();
                return newBalance;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public double withdraw(long accountNumber, double amount)
            throws SQLException, InvalidAccountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than $0.00.");
        }

        Account account = getAccount(accountNumber);

        if (amount > account.getBalance()) {
            throw new InsufficientBalanceException(
                    String.format("Insufficient funds. Available balance: $%.2f, Requested: $%.2f",
                            account.getBalance(), amount));
        }

        double newBalance = account.getBalance() - amount;

        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        String logSql = "INSERT INTO transactions (account_number, transaction_type, amount, transaction_reference) VALUES (?, ?, ?, ?)";

        try (Connection conn = connectionSupplier.get()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql);
                 PreparedStatement logPs = conn.prepareStatement(logSql)) {

                updatePs.setDouble(1, newBalance);
                updatePs.setLong(2, accountNumber);
                updatePs.executeUpdate();

                logPs.setLong(1, accountNumber);
                logPs.setString(2, "WITHDRAWAL");
                logPs.setDouble(3, amount);
                logPs.setString(4, AccountNumberGenerator.generateTransferReference());
                logPs.executeUpdate();

                conn.commit();
                return newBalance;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public double checkBalance(long accountNumber) throws SQLException, InvalidAccountException {
        return getAccount(accountNumber).getBalance();
    }
    
    @Override
    public String transferFunds(long fromAccountNumber, long toAccountNumber, double amount)
            throws SQLException, InvalidAccountException, InsufficientBalanceException {
        if (fromAccountNumber == toAccountNumber) {
            throw new IllegalArgumentException("Source and destination accounts cannot be the same.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than $0.00.");
        }

        Account sourceAccount = getAccount(fromAccountNumber);
        Account targetAccount = getAccount(toAccountNumber);

        if (amount > sourceAccount.getBalance()) {
            throw new InsufficientBalanceException(
                    String.format("Insufficient funds for transfer. Available: $%.2f, Requested: $%.2f",
                            sourceAccount.getBalance(), amount));
        }

        String reference = AccountNumberGenerator.generateTransferReference();
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        String logSql = "INSERT INTO transactions (account_number, transaction_type, amount, transaction_reference) VALUES (?, ?, ?, ?)";

        try (Connection conn = connectionSupplier.get()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql);
                 PreparedStatement logPs = conn.prepareStatement(logSql)) {

                // 1. Debit source account
                updatePs.setDouble(1, sourceAccount.getBalance() - amount);
                updatePs.setLong(2, fromAccountNumber);
                updatePs.executeUpdate();

                // 2. Credit destination account
                updatePs.setDouble(1, targetAccount.getBalance() + amount);
                updatePs.setLong(2, toAccountNumber);
                updatePs.executeUpdate();

                // 3. Log TRANSFER_DEBIT
                logPs.setLong(1, fromAccountNumber);
                logPs.setString(2, "TRANSFER_DEBIT");
                logPs.setDouble(3, amount);
                logPs.setString(4, reference);
                logPs.executeUpdate();

                // 4. Log TRANSFER_CREDIT
                logPs.setLong(1, toAccountNumber);
                logPs.setString(2, "TRANSFER_CREDIT");
                logPs.setDouble(3, amount);
                logPs.setString(4, reference);
                logPs.executeUpdate();

                conn.commit();
                return reference;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
    
    @Override
    public List<Transaction> getTransactionHistory(long accountNumber) throws SQLException, InvalidAccountException {
        getAccount(accountNumber);

        String joinSql = "SELECT t.transaction_id, t.account_number, t.transaction_type, " +
                         "t.amount, t.transaction_reference, t.transaction_date, " +
                         "a.account_type, c.customer_name " +
                         "FROM transactions t " +
                         "INNER JOIN accounts a ON t.account_number = a.account_number " +
                         "INNER JOIN customers c ON a.customer_id = c.customer_id " +
                         "WHERE t.account_number = ? " +
                         "ORDER BY t.transaction_date DESC, t.transaction_id DESC";

        List<Transaction> history = new ArrayList<>();

        try (Connection conn = connectionSupplier.get();
             PreparedStatement ps = conn.prepareStatement(joinSql)) {
            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("transaction_date");
                    LocalDateTime txDate = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

                    history.add(new Transaction(
                            rs.getInt("transaction_id"),
                            rs.getLong("account_number"),
                            rs.getString("transaction_type"),
                            rs.getDouble("amount"),
                            rs.getString("transaction_reference"),
                            txDate
                    ));
                }
            }
        }
        return history;
    }
    
    @Override
    public TransactionSummary generateTransactionSummary(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return new TransactionSummary(0, 0.0, 0.0, 0.0);
        }

        long count = transactions.size();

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

        double maxTxn = transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .max()
                .orElse(0.0);

        return new TransactionSummary(count, totalCredits, totalDebits, maxTxn);
    }
	
	private Account mapRowToAccount(ResultSet rs) throws SQLException {
        long accountNumber = rs.getLong("account_number");
        int customerId = rs.getInt("customer_id");
        String type = rs.getString("account_type");
        double balance = rs.getDouble("balance");
        LocalDate createdDate = rs.getDate("created_date").toLocalDate();

        if ("Savings".equalsIgnoreCase(type)) {
            return new SavingsAccount(accountNumber, customerId, balance, createdDate);
        }
        return new CurrentAccount(accountNumber, customerId, balance, createdDate);
    }

    private boolean existsInTable(Connection conn, String sql, long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
	
}


