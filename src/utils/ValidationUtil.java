package utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Input validation and formatting helper methods used across UI and services.
 */
public final class ValidationUtil {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,98}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$|^\\d{10,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PIN_PATTERN = Pattern.compile("^\\d{4,6}$");
    private static final BigDecimal MAX_SINGLE_TXN = new BigDecimal("1000000.00");
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");

    private ValidationUtil() {
        // Utility class
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String validateFullName(String name) {
        if (isBlank(name)) {
            return "Full name is required.";
        }
        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            return "Full name must contain 2-100 valid alphabetic characters.";
        }
        return null;
    }

    public static String validateDateOfBirth(String dobText) {
        if (isBlank(dobText)) {
            return "Date of birth is required (format: YYYY-MM-DD).";
        }
        try {
            LocalDate dob = LocalDate.parse(dobText.trim());
            LocalDate today = LocalDate.now();
            if (dob.isAfter(today)) {
                return "Date of birth cannot be in the future.";
            }
            int age = Period.between(dob, today).getYears();
            if (age < 18) {
                return "Customer must be at least 18 years old to open an account.";
            }
            if (age > 120) {
                return "Please enter a valid date of birth.";
            }
            return null;
        } catch (DateTimeParseException e) {
            return "Invalid date format. Please use YYYY-MM-DD (e.g., 2000-08-15).";
        }
    }

    public static String validatePhone(String phone) {
        if (isBlank(phone)) {
            return "Phone number is required.";
        }
        String cleaned = phone.trim();
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            return "Phone number must be 10-15 digits.";
        }
        return null;
    }

    public static String validateEmail(String email) {
        if (isBlank(email)) {
            return "Email address is required.";
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return "Please enter a valid email address (e.g., name@example.com).";
        }
        return null;
    }

    public static String validateAddress(String address) {
        if (isBlank(address) || address.trim().length() < 5) {
            return "Please enter a complete residential address (minimum 5 characters).";
        }
        if (address.trim().length() > 255) {
            return "Address cannot exceed 255 characters.";
        }
        return null;
    }

    public static String validateIdProofNumber(String idNumber) {
        if (isBlank(idNumber) || idNumber.trim().length() < 5) {
            return "ID proof number must be at least 5 characters.";
        }
        if (idNumber.trim().length() > 40) {
            return "ID proof number cannot exceed 40 characters.";
        }
        return null;
    }

    public static String validatePin(String pin) {
        if (isBlank(pin)) {
            return "PIN is required.";
        }
        if (!PIN_PATTERN.matcher(pin.trim()).matches()) {
            return "PIN must be 4 to 6 numeric digits.";
        }
        return null;
    }

    /**
     * Parses and validates a positive monetary amount with up to 2 decimal places.
     */
    public static BigDecimal parsePositiveAmount(String amountText) {
        if (isBlank(amountText)) {
            throw new IllegalArgumentException("Please enter an amount.");
        }
        try {
            BigDecimal amount = new BigDecimal(amountText.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero.");
            }
            if (amount.scale() > 2) {
                throw new IllegalArgumentException("Amount cannot have more than 2 decimal places.");
            }
            if (amount.compareTo(MAX_SINGLE_TXN) > 0) {
                throw new IllegalArgumentException("Single transaction cannot exceed Rs. 10,00,000.00.");
            }
            return amount.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid numeric amount (e.g., 1500.00).");
        }
    }

    /**
     * Parses a non-negative opening deposit amount (0 or positive).
     */
    public static BigDecimal parseOpeningDeposit(String amountText) {
        if (isBlank(amountText)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        try {
            BigDecimal amount = new BigDecimal(amountText.trim());
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Initial deposit cannot be negative.");
            }
            if (amount.scale() > 2) {
                throw new IllegalArgumentException("Initial deposit cannot have more than 2 decimal places.");
            }
            if (amount.compareTo(MAX_SINGLE_TXN) > 0) {
                throw new IllegalArgumentException("Initial deposit cannot exceed Rs. 10,00,000.00.");
            }
            return amount.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid numeric initial deposit.");
        }
    }

    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return "Rs. 0.00";
        }
        return "Rs. " + CURRENCY_FORMAT.format(amount);
    }
}

