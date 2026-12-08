package services;

import database.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import models.Account;
import models.Customer;
import models.UserSession;
import utils.SecurityUtil;
import utils.ValidationUtil;

/**
 * Manages customer registration, duplicate detection, and account queries.
 */
public class AccountService extends BaseService {

    private static final String CHECK_DUPLICATE_SQL =
            "SELECT phone, email, id_proof_number FROM customers "
            + "WHERE phone = ? OR LOWER(email) = LOWER(?) OR UPPER(id_proof_number) = UPPER(?)";

    private static final String NEXT_CUSTOMER_SEQ_SQL =
            "SELECT COALESCE(MAX(CAST(SUBSTRING(customer_id, 5) AS UNSIGNED)), 1000) + 1 "
            + "FROM customers WHERE customer_id REGEXP '^CUST[0-9]+$'";

    private static final String NEXT_ACCOUNT_SEQ_SQL =
            "SELECT COALESCE(MAX(CAST(SUBSTRING(account_number, 4) AS UNSIGNED)), 1000000) + 1 "
            + "FROM accounts WHERE account_number REGEXP '^ACC[0-9]+$'";

    private static final String INSERT_CUSTOMER_SQL =
            "INSERT INTO customers (customer_id, full_name, date_of_birth, gender, phone, email, address, id_proof_type, id_proof_number) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERT_ACCOUNT_SQL =
            "INSERT INTO accounts (account_number, customer_id, account_type, balance, status) "
            + "VALUES (?, ?, ?, ?, 'ACTIVE')";

    private static final String INSERT_CREDENTIALS_SQL =
            "INSERT INTO credentials (customer_id, account_number, pin_hash, pin_salt) "
            + "VALUES (?, ?, ?, ?)";

    private static final String INSERT_OPENING_TXN_SQL =
            "INSERT INTO transactions (reference_no, account_number, transaction_type, amount, balance_after, description) "
            + "VALUES (?, ?, 'DEPOSIT', ?, ?, ?)";

    private static final String SELECT_ACCOUNT_SQL =
            "SELECT account_number, customer_id, account_type, balance, status, opened_at "
            + "FROM accounts WHERE account_number = ?";

    /**
     * Registers a new customer, creates their bank account and PIN credentials,
     * and optionally records an opening deposit inside a single database transaction.
     */
    public UserSession registerCustomer(Customer customer, String accountType,
                                        BigDecimal initialDeposit, String rawPin) throws SQLException {
        validateRegistrationInputs(customer, accountType, initialDeposit, rawPin);

        return executeInTransaction(conn -> {
            ensureNoDuplicates(conn, customer);

            String customerId = generateNextCustomerId(conn);
            String accountNumber = generateNextAccountNumber(conn);
            customer.setCustomerId(customerId);

            try (PreparedStatement custPs = conn.prepareStatement(INSERT_CUSTOMER_SQL)) {
                custPs.setString(1, customerId);
                custPs.setString(2, customer.getFullName().trim());
                custPs.setDate(3, Date.valueOf(customer.getDateOfBirth()));
                custPs.setString(4, customer.getGender());
                custPs.setString(5, customer.getPhone().trim());
                custPs.setString(6, customer.getEmail().trim().toLowerCase());
                custPs.setString(7, customer.getAddress().trim());
                custPs.setString(8, customer.getIdProofType());
                custPs.setString(9, customer.getIdProofNumber().trim().toUpperCase());
                custPs.executeUpdate();
            }

            try (PreparedStatement accPs = conn.prepareStatement(INSERT_ACCOUNT_SQL)) {
                accPs.setString(1, accountNumber);
                accPs.setString(2, customerId);
                accPs.setString(3, accountType.toUpperCase());
                accPs.setBigDecimal(4, initialDeposit);
                accPs.executeUpdate();
            }

            String salt = SecurityUtil.generateSalt();
            String pinHash = SecurityUtil.hashPin(rawPin, salt);

            try (PreparedStatement credPs = conn.prepareStatement(INSERT_CREDENTIALS_SQL)) {
                credPs.setString(1, customerId);
                credPs.setString(2, accountNumber);
                credPs.setString(3, pinHash);
                credPs.setString(4, salt);
                credPs.executeUpdate();
            }

            if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
                try (PreparedStatement txnPs = conn.prepareStatement(INSERT_OPENING_TXN_SQL)) {
                    txnPs.setString(1, SecurityUtil.generateReferenceNumber());
                    txnPs.setString(2, accountNumber);
                    txnPs.setBigDecimal(3, initialDeposit);
                    txnPs.setBigDecimal(4, initialDeposit);
                    txnPs.setString(5, "Initial Account Opening Deposit");
                    txnPs.executeUpdate();
                }
            }

            Account createdAccount = new Account(
                    accountNumber,
                    customerId,
                    accountType.toUpperCase(),
                    initialDeposit,
                    "ACTIVE",
                    null
            );

            return new UserSession(customer, createdAccount);
        });
    }

    /**
     * Fetches the latest account details (including current balance) from MySQL.
     */
    public Account getAccountByNumber(String accountNumber) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ACCOUNT_SQL)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Account not found: " + accountNumber);
                }
                return new Account(
                        rs.getString("account_number"),
                        rs.getString("customer_id"),
                        rs.getString("account_type"),
                        rs.getBigDecimal("balance"),
                        rs.getString("status"),
                        rs.getTimestamp("opened_at")
                );
            }
        }
    }

    /**
     * Convenience method returning only the live account balance from MySQL.
     */
    public BigDecimal getCurrentBalance(String accountNumber) throws SQLException {
        return getAccountByNumber(accountNumber).getBalance();
    }

    private void validateRegistrationInputs(Customer customer, String accountType,
                                            BigDecimal initialDeposit, String rawPin) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer details are required.");
        }
        String err = ValidationUtil.validateFullName(customer.getFullName());
        if (err != null) {
            throw new IllegalArgumentException(err);
        }
        if (customer.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required.");
        }
        err = ValidationUtil.validatePhone(customer.getPhone());
        if (err != null) {
            throw new IllegalArgumentException(err);
        }
        err = ValidationUtil.validateEmail(customer.getEmail());
        if (err != null) {
            throw new IllegalArgumentException(err);
        }
        err = ValidationUtil.validateAddress(customer.getAddress());
        if (err != null) {
            throw new IllegalArgumentException(err);
        }
        err = ValidationUtil.validateIdProofNumber(customer.getIdProofNumber());
        if (err != null) {
            throw new IllegalArgumentException(err);
        }
        if (!"SAVINGS".equalsIgnoreCase(accountType) && !"CURRENT".equalsIgnoreCase(accountType)) {
            throw new IllegalArgumentException("Account type must be SAVINGS or CURRENT.");
        }
        if (initialDeposit == null || initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }
        err = ValidationUtil.validatePin(rawPin);
        if (err != null) {
            throw new IllegalArgumentException(err);
        }
    }

    private void ensureNoDuplicates(Connection conn, Customer customer) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(CHECK_DUPLICATE_SQL)) {
            ps.setString(1, customer.getPhone().trim());
            ps.setString(2, customer.getEmail().trim());
            ps.setString(3, customer.getIdProofNumber().trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (customer.getPhone().trim().equals(rs.getString("phone"))) {
                        throw new IllegalArgumentException(
                                "An account with this phone number already exists.");
                    }
                    if (customer.getEmail().trim().equalsIgnoreCase(rs.getString("email"))) {
                        throw new IllegalArgumentException(
                                "An account with this email address already exists.");
                    }
                    throw new IllegalArgumentException(
                            "An account with this ID proof number already exists.");
                }
            }
        }
    }

    private String generateNextCustomerId(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(NEXT_CUSTOMER_SEQ_SQL);
             ResultSet rs = ps.executeQuery()) {
            long next = rs.next() ? rs.getLong(1) : 1001L;
            return "CUST" + next;
        }
    }

    private String generateNextAccountNumber(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(NEXT_ACCOUNT_SEQ_SQL);
             ResultSet rs = ps.executeQuery()) {
            long next = rs.next() ? rs.getLong(1) : 1000001L;
            return "ACC" + next;
        }
    }
}

