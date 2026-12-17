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
import com.banking.model.AccountType;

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
		validateRequiredText(name, "Customer name");
        validateRequiredText(email, "Email");
        validateRequiredText(phone, "Phone number");

        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        phone = phone.trim();

        if (name.length() > 100) {
            throw new IllegalArgumentException("Customer name cannot exceed 100 characters.");
        }
        if (email.length() > 100 || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (phone.length() > 20 || !phone.matches("^[+()0-9 .-]+$")) {
            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
        int phoneDigits = phone.replaceAll("[^0-9]", "").length();
        if (phoneDigits < 7 || phoneDigits > 15) {
            throw new IllegalArgumentException("Phone number must contain between 7 and 15 digits.");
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
		validateCustomerId(customerId);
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
		validateCustomerId(customerId);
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
		validateCustomerId(customerId);
        AccountType normalizedType = AccountType.fromInput(accountType);
		getCustomerDetails(customerId);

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
                ps.setString(3, normalizedType.getDisplayName());
                ps.setDouble(4, 0.00);
                ps.setDate(5, Date.valueOf(createdDate));
                ps.executeUpdate();
            }

            return normalizedType == AccountType.SAVINGS
                    ? new SavingsAccount(accountNumber, customerId, 0.00, createdDate)
                    : new CurrentAccount(accountNumber, customerId, 0.00, createdDate);
        }
	}
	
	@Override
    public Account getAccount(long accountNumber) throws SQLException, InvalidAccountException {
		validateAccountNumber(accountNumber);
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
        validateAccountNumber(accountNumber);
        validateAmount(amount, "Deposit");

        Account account = getAccount(accountNumber);
        double newBalance = account.getBalance() + amount;
        return executeBalanceUpdate(accountNumber, newBalance, amount, "DEPOSIT");
    }

    @Override
    public double withdraw(long accountNumber, double amount)
            throws SQLException, InvalidAccountException, InsufficientBalanceException {
        validateAccountNumber(accountNumber);
        validateAmount(amount, "Withdrawal");

        Account account = getAccount(accountNumber);
        account.validateWithdrawal(amount);

        double newBalance = account.getBalance() - amount;
        return executeBalanceUpdate(accountNumber, newBalance, amount, "WITHDRAWAL");
    }

    @Override
    public double checkBalance(long accountNumber) throws SQLException, InvalidAccountException {
        validateAccountNumber(accountNumber);
        return getAccount(accountNumber).getBalance();
    }
    
    @Override
    public String transferFunds(long fromAccountNumber, long toAccountNumber, double amount)
            throws SQLException, InvalidAccountException, InsufficientBalanceException {
        validateAccountNumber(fromAccountNumber);
        validateAccountNumber(toAccountNumber);
        validateAmount(amount, "Transfer");
        if (fromAccountNumber == toAccountNumber) {
            throw new IllegalArgumentException("Source and destination accounts cannot be the same.");
        }

        Account sourceAccount = getAccount(fromAccountNumber);
        Account targetAccount = getAccount(toAccountNumber);

        sourceAccount.validateWithdrawal(amount);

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
        validateAccountNumber(accountNumber);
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
        if (transactions == null) {
            throw new IllegalArgumentException("Transaction list cannot be null.");
        }
        for (Transaction transaction : transactions) {
            if (transaction == null) {
                throw new IllegalArgumentException("Transaction list cannot contain null entries.");
            }
        }
        return TransactionSummary.from(transactions);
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
	
    private double executeBalanceUpdate(long accountNumber, double newBalance,
            double amount, String transactionType) throws SQLException {
        validateAccountNumber(accountNumber);
        validateAmount(amount, transactionType);
        if (!Double.isFinite(newBalance) || newBalance < 0) {
            throw new IllegalArgumentException("The resulting balance is invalid.");
        }

        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        String logSql = "INSERT INTO transactions (account_number, transaction_type, amount, transaction_reference) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = connectionSupplier.get()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql);
                 PreparedStatement logPs = conn.prepareStatement(logSql)) {

                updatePs.setDouble(1, newBalance);
                updatePs.setLong(2, accountNumber);
                updatePs.executeUpdate();

                logPs.setLong(1, accountNumber);
                logPs.setString(2, transactionType);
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

    private void validateCustomerId(int customerId) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be a positive number.");
        }
    }

    private void validateAccountNumber(long accountNumber) {
        if (accountNumber <= 0) {
            throw new IllegalArgumentException("Account number must be a positive number.");
        }
    }

    private void validateRequiredText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }

    private void validateAmount(double amount, String operation) {
        if (!Double.isFinite(amount)) {
            throw new IllegalArgumentException(operation + " amount must be a valid number.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException(operation + " amount must be greater than $0.00.");
        }
        try {
            java.math.BigDecimal decimal = java.math.BigDecimal.valueOf(amount);
            if (decimal.scale() > 2) {
                throw new IllegalArgumentException(operation + " amount cannot have more than 2 decimal places.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(operation + " amount is invalid.");
        }
    }
}