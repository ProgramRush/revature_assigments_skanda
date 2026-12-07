package com.banking.operations;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.utility.AccountNumberGenerator;

import java.time.LocalDate;
import java.util.*;
import java.sql.*;
import java.sql.Date;



public class BankingOperations implements BankOperations {
	@Override
    public Customer createCustomer(String name, String email, String phone) throws SQLException {
		if (name == null || name.isBlank() || email == null || email.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Customer name, email, and phone cannot be empty.");
        }
		String insertSql = "INSERT INTO customers (customer_id, customer_name, email, phone) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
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

        try (Connection conn = DBConnection.getConnection();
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

        try (Connection conn = DBConnection.getConnection();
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

        try (Connection conn = DBConnection.getConnection()) {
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

        try (Connection conn = DBConnection.getConnection();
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


