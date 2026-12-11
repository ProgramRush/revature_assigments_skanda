package com.banking.operations;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankingOperationsTest {

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private ResultSet mockResultSet;

    private BankingOperations bankingOperations;

    @BeforeEach
    void setUp() {
        bankingOperations = new BankingOperations(() -> mockConnection);
    }

    // ================= MILESTONE 5 TESTS =================

    @Test
    @DisplayName("createCustomer inserts valid customer and returns populated Customer object")
    void testCreateCustomer_Success() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false); // ID does not exist yet
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        Customer customer = bankingOperations.createCustomer("Skanda Vijaykumar", "skanda@example.com", "248-555-0199");

        assertNotNull(customer);
        assertEquals("Skanda Vijaykumar", customer.getCustomerName());
        assertEquals("skanda@example.com", customer.getEmail());
        assertTrue(customer.getCustomerId() >= 100000 && customer.getCustomerId() <= 999999);
        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    @DisplayName("createCustomer throws IllegalArgumentException on duplicate email constraint")
    void testCreateCustomer_DuplicateEmail() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);
        when(mockPreparedStatement.executeUpdate()).thenThrow(new SQLIntegrityConstraintViolationException("Duplicate entry"));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bankingOperations.createCustomer("Jane Doe", "dup@example.com", "555-1234"));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("createCustomer rejects blank input fields")
    void testCreateCustomer_BlankInput() {
        assertThrows(IllegalArgumentException.class,
                () -> bankingOperations.createCustomer("", "test@example.com", "555-0000"));
        verifyNoInteractions(mockConnection);
    }

    @Test
    @DisplayName("getCustomerDetails throws InvalidAccountException when customer ID is missing")
    void testGetCustomerDetails_NotFound() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        assertThrows(InvalidAccountException.class, () -> bankingOperations.getCustomerDetails(999999));
    }

    @Test
    @DisplayName("createBankAccount creates SavingsAccount when customer exists")
    void testCreateBankAccount_SavingsSuccess() throws SQLException, InvalidAccountException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        // 1st next() = true (customer exists), 2nd next() = false (account number unique)
        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getInt("customer_id")).thenReturn(123456);
        when(mockResultSet.getString("customer_name")).thenReturn("Skanda");
        when(mockResultSet.getString("email")).thenReturn("skanda@example.com");
        when(mockResultSet.getString("phone")).thenReturn("248-555-0100");
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        Account account = bankingOperations.createBankAccount(123456, "1");

        assertNotNull(account);
        assertInstanceOf(SavingsAccount.class, account);
        assertEquals(0.00, account.getBalance(), 0.001);
        assertEquals("Savings", account.getAccountType());
    }

    @Test
    @DisplayName("createBankAccount rejects invalid account type")
    void testCreateBankAccount_InvalidType() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt("customer_id")).thenReturn(123456);
        when(mockResultSet.getString("customer_name")).thenReturn("Skanda");
        when(mockResultSet.getString("email")).thenReturn("skanda@example.com");
        when(mockResultSet.getString("phone")).thenReturn("248-555-0100");

        assertThrows(IllegalArgumentException.class,
                () -> bankingOperations.createBankAccount(123456, "CryptoWallet"));
    }

    // ================= MILESTONE 6 TESTS =================

    @Test
    @DisplayName("deposit updates account balance and commits transaction")
    void testDeposit_Success() throws SQLException, InvalidAccountException {
        mockExistingAccount(1000000001L, 123456, "Savings", 200.00);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        double updatedBalance = bankingOperations.deposit(1000000001L, 150.00);

        assertEquals(350.00, updatedBalance, 0.001);
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).commit();
        verify(mockConnection, never()).rollback();
    }

    @Test
    @DisplayName("deposit rejects zero or negative amount")
    void testDeposit_NegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> bankingOperations.deposit(1000000001L, -25.00));
        assertThrows(IllegalArgumentException.class, () -> bankingOperations.deposit(1000000001L, 0.00));
        verifyNoInteractions(mockConnection);
    }

    @Test
    @DisplayName("withdraw deducts balance and commits when funds are sufficient")
    void testWithdraw_Success() throws SQLException, InvalidAccountException, InsufficientBalanceException {
        mockExistingAccount(1000000001L, 123456, "Savings", 500.00);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        double updatedBalance = bankingOperations.withdraw(1000000001L, 125.00);

        assertEquals(375.00, updatedBalance, 0.001);
        verify(mockConnection).commit();
    }

    @Test
    @DisplayName("withdraw throws InsufficientBalanceException when amount exceeds balance")
    void testWithdraw_InsufficientBalance() throws SQLException {
        mockExistingAccount(1000000001L, 123456, "Savings", 100.00);

        assertThrows(InsufficientBalanceException.class,
                () -> bankingOperations.withdraw(1000000001L, 250.00));

        verify(mockConnection, never()).commit();
    }

    // ================= MILESTONE 7 TESTS =================

    @Test
    @DisplayName("transferFunds debits sender, credits receiver, logs both, and commits")
    void testTransferFunds_Success() throws SQLException, InvalidAccountException, InsufficientBalanceException {
        PreparedStatement selectPs = mock(PreparedStatement.class);
        ResultSet senderRs = mock(ResultSet.class);
        ResultSet receiverRs = mock(ResultSet.class);
        PreparedStatement updatePs = mock(PreparedStatement.class);
        PreparedStatement logPs = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement(startsWith("SELECT"))).thenReturn(selectPs);
        when(mockConnection.prepareStatement(startsWith("UPDATE"))).thenReturn(updatePs);
        when(mockConnection.prepareStatement(startsWith("INSERT"))).thenReturn(logPs);

        when(selectPs.executeQuery()).thenReturn(senderRs, receiverRs);

        // Sender account ($1000)
        when(senderRs.next()).thenReturn(true);
        when(senderRs.getLong("account_number")).thenReturn(1111111111L);
        when(senderRs.getInt("customer_id")).thenReturn(100001);
        when(senderRs.getString("account_type")).thenReturn("Savings");
        when(senderRs.getDouble("balance")).thenReturn(1000.00);
        when(senderRs.getDate("created_date")).thenReturn(Date.valueOf(LocalDate.now()));

        // Receiver account ($250)
        when(receiverRs.next()).thenReturn(true);
        when(receiverRs.getLong("account_number")).thenReturn(2222222222L);
        when(receiverRs.getInt("customer_id")).thenReturn(100002);
        when(receiverRs.getString("account_type")).thenReturn("Current");
        when(receiverRs.getDouble("balance")).thenReturn(250.00);
        when(receiverRs.getDate("created_date")).thenReturn(Date.valueOf(LocalDate.now()));

        String ref = bankingOperations.transferFunds(1111111111L, 2222222222L, 300.00);

        assertNotNull(ref);
        assertTrue(ref.startsWith("TXN-"));
        verify(updatePs, times(2)).executeUpdate();
        verify(logPs, times(2)).executeUpdate();
        verify(mockConnection).commit();
        verify(mockConnection, never()).rollback();
    }

    @Test
    @DisplayName("transferFunds rolls back JDBC transaction when SQL error occurs mid-transfer")
    void testTransferFunds_RollbackOnFailure() throws SQLException {
        PreparedStatement selectPs = mock(PreparedStatement.class);
        ResultSet senderRs = mock(ResultSet.class);
        ResultSet receiverRs = mock(ResultSet.class);
        PreparedStatement updatePs = mock(PreparedStatement.class);
        PreparedStatement logPs = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement(startsWith("SELECT"))).thenReturn(selectPs);
        when(mockConnection.prepareStatement(startsWith("UPDATE"))).thenReturn(updatePs);
        when(mockConnection.prepareStatement(startsWith("INSERT"))).thenReturn(logPs);
        when(selectPs.executeQuery()).thenReturn(senderRs, receiverRs);

        when(senderRs.next()).thenReturn(true);
        when(senderRs.getLong("account_number")).thenReturn(1111111111L);
        when(senderRs.getInt("customer_id")).thenReturn(100001);
        when(senderRs.getString("account_type")).thenReturn("Savings");
        when(senderRs.getDouble("balance")).thenReturn(1000.00);
        when(senderRs.getDate("created_date")).thenReturn(Date.valueOf(LocalDate.now()));

        when(receiverRs.next()).thenReturn(true);
        when(receiverRs.getLong("account_number")).thenReturn(2222222222L);
        when(receiverRs.getInt("customer_id")).thenReturn(100002);
        when(receiverRs.getString("account_type")).thenReturn("Current");
        when(receiverRs.getDouble("balance")).thenReturn(250.00);
        when(receiverRs.getDate("created_date")).thenReturn(Date.valueOf(LocalDate.now()));

        // Simulate failure during the second UPDATE (crediting receiver)
        when(updatePs.executeUpdate()).thenReturn(1).thenThrow(new SQLException("Simulated DB connection drop"));

        assertThrows(SQLException.class,
                () -> bankingOperations.transferFunds(1111111111L, 2222222222L, 300.00));

        verify(mockConnection).rollback();
        verify(mockConnection, never()).commit();
    }

    @Test
    @DisplayName("transferFunds rejects transferring to the same account")
    void testTransferFunds_SameAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> bankingOperations.transferFunds(1111111111L, 1111111111L, 50.00));
        verifyNoInteractions(mockConnection);
    }

    // ================= MILESTONE 8 & 9 TESTS =================

    @Test
    @DisplayName("getTransactionHistory returns ordered Transaction list from JOIN query")
    void testGetTransactionHistory_Success() throws SQLException, InvalidAccountException {
        PreparedStatement accountPs = mock(PreparedStatement.class);
        ResultSet accountRs = mock(ResultSet.class);
        PreparedStatement historyPs = mock(PreparedStatement.class);
        ResultSet historyRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(contains("FROM accounts WHERE"))).thenReturn(accountPs);
        when(mockConnection.prepareStatement(contains("INNER JOIN"))).thenReturn(historyPs);

        when(accountPs.executeQuery()).thenReturn(accountRs);
        when(accountRs.next()).thenReturn(true);
        when(accountRs.getLong("account_number")).thenReturn(1000000001L);
        when(accountRs.getInt("customer_id")).thenReturn(123456);
        when(accountRs.getString("account_type")).thenReturn("Savings");
        when(accountRs.getDouble("balance")).thenReturn(400.00);
        when(accountRs.getDate("created_date")).thenReturn(Date.valueOf(LocalDate.now()));

        when(historyPs.executeQuery()).thenReturn(historyRs);
        when(historyRs.next()).thenReturn(true, true, false);
        when(historyRs.getInt("transaction_id")).thenReturn(2, 1);
        when(historyRs.getLong("account_number")).thenReturn(1000000001L);
        when(historyRs.getString("transaction_type")).thenReturn("WITHDRAWAL", "DEPOSIT");
        when(historyRs.getDouble("amount")).thenReturn(100.00, 500.00);
        when(historyRs.getString("transaction_reference")).thenReturn("TXN-22222222", "TXN-11111111");
        when(historyRs.getTimestamp("transaction_date")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        List<Transaction> history = bankingOperations.getTransactionHistory(1000000001L);

        assertEquals(2, history.size());
        assertEquals("WITHDRAWAL", history.get(0).getTransactionType());
        assertEquals(500.00, history.get(1).getAmount(), 0.001);
    }

    @Test
    @DisplayName("generateTransactionSummary calculates credits, debits, net flow, and max using Streams")
    void testGenerateTransactionSummary_Calculations() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction(1, 1000000001L, "DEPOSIT", 1000.00, "TXN-1", LocalDateTime.now()),
                new Transaction(2, 1000000001L, "WITHDRAWAL", 200.00, "TXN-2", LocalDateTime.now()),
                new Transaction(3, 1000000001L, "TRANSFER_CREDIT", 350.00, "TXN-3", LocalDateTime.now()),
                new Transaction(4, 1000000001L, "TRANSFER_DEBIT", 150.00, "TXN-4", LocalDateTime.now())
        );

        TransactionSummary summary = bankingOperations.generateTransactionSummary(transactions);

        assertEquals(4, summary.getTotalTransactions());
        assertEquals(1350.00, summary.getTotalCredits(), 0.001);
        assertEquals(350.00, summary.getTotalDebits(), 0.001);
        assertEquals(1000.00, summary.getNetFlow(), 0.001);
        assertEquals(1000.00, summary.getLargestTransaction(), 0.001);
    }

    @Test
    @DisplayName("generateTransactionSummary handles empty transaction list gracefully")
    void testGenerateTransactionSummary_EmptyList() {
        TransactionSummary summary = bankingOperations.generateTransactionSummary(Collections.emptyList());

        assertEquals(0, summary.getTotalTransactions());
        assertEquals(0.0, summary.getTotalCredits(), 0.001);
        assertEquals(0.0, summary.getTotalDebits(), 0.001);
        assertEquals(0.0, summary.getNetFlow(), 0.001);
    }

    // ================= HELPER =================

    private void mockExistingAccount(long accNum, int custId, String type, double balance) throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getLong("account_number")).thenReturn(accNum);
        when(mockResultSet.getInt("customer_id")).thenReturn(custId);
        when(mockResultSet.getString("account_type")).thenReturn(type);
        when(mockResultSet.getDouble("balance")).thenReturn(balance);
        when(mockResultSet.getDate("created_date")).thenReturn(Date.valueOf(LocalDate.now()));
    }
}