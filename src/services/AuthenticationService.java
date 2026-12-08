package services;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import models.Account;
import models.Customer;
import models.UserSession;
import utils.SecurityUtil;
import utils.ValidationUtil;

/**
 * Handles customer login authentication and secure PIN updates.
 */
public class AuthenticationService extends BaseService {

    private static final String LOGIN_SQL =
            "SELECT c.customer_id, c.full_name, c.date_of_birth, c.gender, c.phone, "
            + "c.email, c.address, c.id_proof_type, c.id_proof_number, c.created_at, "
            + "a.account_number, a.account_type, a.balance, a.status, a.opened_at, "
            + "cr.pin_hash, cr.pin_salt "
            + "FROM credentials cr "
            + "INNER JOIN customers c ON cr.customer_id = c.customer_id "
            + "INNER JOIN accounts a ON cr.account_number = a.account_number "
            + "WHERE UPPER(cr.customer_id) = UPPER(?) OR UPPER(cr.account_number) = UPPER(?)";

    private static final String SELECT_PIN_FOR_UPDATE_SQL =
            "SELECT pin_hash, pin_salt FROM credentials WHERE customer_id = ? FOR UPDATE";

    private static final String UPDATE_PIN_SQL =
            "UPDATE credentials SET pin_hash = ?, pin_salt = ? WHERE customer_id = ?";

    /**
     * Authenticates a customer using either Customer ID or Account Number along with PIN.
     */
    public UserSession login(String identifier, String rawPin) throws SQLException {
        if (ValidationUtil.isBlank(identifier)) {
            throw new IllegalArgumentException("Please enter your Customer ID or Account Number.");
        }
        if (ValidationUtil.isBlank(rawPin)) {
            throw new IllegalArgumentException("Please enter your PIN.");
        }

        String trimmedId = identifier.trim();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(LOGIN_SQL)) {

            ps.setString(1, trimmedId);
            ps.setString(2, trimmedId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SecurityException("Invalid Customer/Account ID or PIN.");
                }

                String storedHash = rs.getString("pin_hash");
                String storedSalt = rs.getString("pin_salt");

                if (!SecurityUtil.verifyPin(rawPin, storedSalt, storedHash)) {
                    throw new SecurityException("Invalid Customer/Account ID or PIN.");
                }

                String status = rs.getString("status");
                if (!"ACTIVE".equalsIgnoreCase(status)) {
                    throw new SecurityException("This account is currently " + status + ". Please contact the bank.");
                }

                Customer customer = new Customer(
                        rs.getString("customer_id"),
                        rs.getString("full_name"),
                        rs.getDate("date_of_birth").toLocalDate(),
                        rs.getString("gender"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("id_proof_type"),
                        rs.getString("id_proof_number"),
                        rs.getTimestamp("created_at")
                );

                Account account = new Account(
                        rs.getString("account_number"),
                        rs.getString("customer_id"),
                        rs.getString("account_type"),
                        rs.getBigDecimal("balance"),
                        status,
                        rs.getTimestamp("opened_at")
                );

                return new UserSession(customer, account);
            }
        }
    }

    /**
     * Verifies the old PIN and updates credentials with a newly salted SHA-256 PIN hash.
     */
    public void changePin(String customerId, String oldPin, String newPin, String confirmPin) throws SQLException {
        if (ValidationUtil.isBlank(oldPin)) {
            throw new IllegalArgumentException("Please enter your current PIN.");
        }
        String newPinError = ValidationUtil.validatePin(newPin);
        if (newPinError != null) {
            throw new IllegalArgumentException(newPinError);
        }
        if (!newPin.equals(confirmPin)) {
            throw new IllegalArgumentException("New PIN and Confirm PIN do not match.");
        }
        if (oldPin.equals(newPin)) {
            throw new IllegalArgumentException("New PIN must be different from your current PIN.");
        }

        executeInTransaction(conn -> {
            String currentHash;
            String currentSalt;

            try (PreparedStatement selectPs = conn.prepareStatement(SELECT_PIN_FOR_UPDATE_SQL)) {
                selectPs.setString(1, customerId);
                try (ResultSet rs = selectPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Credentials record not found for customer: " + customerId);
                    }
                    currentHash = rs.getString("pin_hash");
                    currentSalt = rs.getString("pin_salt");
                }
            }

            if (!SecurityUtil.verifyPin(oldPin, currentSalt, currentHash)) {
                throw new SecurityException("Current PIN is incorrect.");
            }

            String newSalt = SecurityUtil.generateSalt();
            String newHash = SecurityUtil.hashPin(newPin, newSalt);

            try (PreparedStatement updatePs = conn.prepareStatement(UPDATE_PIN_SQL)) {
                updatePs.setString(1, newHash);
                updatePs.setString(2, newSalt);
                updatePs.setString(3, customerId);
                int updated = updatePs.executeUpdate();
                if (updated != 1) {
                    throw new SQLException("Failed to update PIN in database.");
                }
            }
            return null;
        });
    }
}

