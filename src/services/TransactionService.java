package services;

import database.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import models.Transaction;
import utils.SecurityUtil;
import utils.ValidationUtil;

/**
 * Handles atomic deposit, withdrawal, and mini statement retrieval operations.
 */
public class TransactionService extends BaseService {

    private static final String LOCK_ACCOUNT_SQL =
            "SELECT balance, status FROM accounts WHERE account_number = ? FOR UPDATE";

    private static final String UPDATE_BALANCE_SQL =
            "UPDATE accounts SET balance = ? WHERE account_number = ?";

    private static final String INSERT_TXN_SQL =
            "INSERT INTO transactions (reference_no, account_number, transaction_type, amount, balance_after, description) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String MINI_STATEMENT_SQL =
            "SELECT transaction_id, reference_no, account_number, transaction_type, "
            + "amount, balance_after, description, transaction_date "
            + "FROM transactions WHERE account_number = ? "
            + "ORDER BY transaction_date DESC, transaction_id DESC LIMIT ?";

    /**
     * Atomically deposits a positive amount into the account and records the transaction.
     */
    public Transaction deposit(String accountNumber, BigDecimal amount, String description) throws SQLException {
        validateTransactionAmount(amount);
        String cleanDesc = ValidationUtil.isBlank(description) ? "Cash Deposit" : description.trim();
        return processBalanceChange(accountNumber, "DEPOSIT", amount, cleanDesc);
    }

    /**
     * Atomically withdraws a positive amount if sufficient balance exists and records the transaction.
     */
    public Transaction withdraw(String accountNumber, BigDecimal amount, String description) throws SQLException {
        validateTransactionAmount(amount);
        String cleanDesc = ValidationUtil.isBlank(description) ? "ATM Cash Withdrawal" : description.trim();
        return processBalanceChange(accountNumber, "WITHDRAWAL", amount, cleanDesc);
    }

    /**
     * Retrieves recent transactions for the specified account (most recent first).
     */
    public List<Transaction> getMiniStatement(String accountNumber, int limit) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        int safeLimit = Math.max(1, Math.min(limit, 100));

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(MINI_STATEMENT_SQL)) {

            ps.setString(1, accountNumber);
            ps.setInt(2, safeLimit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            rs.getLong("transaction_id"),
                            rs.getString("reference_no"),
                            rs.getString("account_number"),
                            rs.getString("transaction_type"),
                            rs.getBigDecimal("amount"),
                            rs.getBigDecimal("balance_after"),
                            rs.getString("description"),
                            rs.getTimestamp("transaction_date")
                    ));
                }
            }
        }
        return list;
    }

    private Transaction processBalanceChange(String accountNumber, String txnType,
                                             BigDecimal amount, String description) throws SQLException {
        return executeInTransaction(conn -> {
            BigDecimal currentBalance;
            String status;

            try (PreparedStatement lockPs = conn.prepareStatement(LOCK_ACCOUNT_SQL)) {
                lockPs.setString(1, accountNumber);
                try (ResultSet rs = lockPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Account not found: " + accountNumber);
                    }
                    currentBalance = rs.getBigDecimal("balance");
                    status = rs.getString("status");
                }
            }

            if (!"ACTIVE".equalsIgnoreCase(status)) {
                throw new IllegalStateException("Account is " + status + " and cannot process transactions.");
            }

            BigDecimal newBalance;
            if ("DEPOSIT".equals(txnType)) {
                newBalance = currentBalance.add(amount);
            } else {
                if (currentBalance.compareTo(amount) < 0) {
                    throw new IllegalStateException(
                            "Insufficient balance. Available balance is "
                                    + ValidationUtil.formatCurrency(currentBalance) + ".");
                }
                newBalance = currentBalance.subtract(amount);
            }

            try (PreparedStatement updatePs = conn.prepareStatement(UPDATE_BALANCE_SQL)) {
                updatePs.setBigDecimal(1, newBalance);
                updatePs.setString(2, accountNumber);
                int updated = updatePs.executeUpdate();
                if (updated != 1) {
                    throw new SQLException("Failed to update account balance.");
                }
            }

            String referenceNo = SecurityUtil.generateReferenceNumber();
            long generatedId = 0L;

            try (PreparedStatement insertPs = conn.prepareStatement(INSERT_TXN_SQL, Statement.RETURN_GENERATED_KEYS)) {
                insertPs.setString(1, referenceNo);
                insertPs.setString(2, accountNumber);
                insertPs.setString(3, txnType);
                insertPs.setBigDecimal(4, amount);
                insertPs.setBigDecimal(5, newBalance);
                insertPs.setString(6, description);
                insertPs.executeUpdate();

                try (ResultSet keys = insertPs.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getLong(1);
                    }
                }
            }

            return new Transaction(
                    generatedId,
                    referenceNo,
                    accountNumber,
                    txnType,
                    amount,
                    newBalance,
                    description,
                    new java.sql.Timestamp(System.currentTimeMillis())
            );
        });
    }

    private void validateTransactionAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero.");
        }
    }
}

