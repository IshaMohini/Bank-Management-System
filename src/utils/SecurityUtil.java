package utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Security utilities for salted PIN hashing and transaction reference generation.
 */
public final class SecurityUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter REF_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private SecurityUtil() {
        // Utility class
    }

    /**
     * Generates a cryptographically secure 16-byte random salt encoded as hex.
     */
    public static String generateSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return bytesToHex(bytes);
    }

    /**
     * Computes SHA-256 hash of (salt + ":" + rawPin) as lowercase hex.
     */
    public static String hashPin(String rawPin, String salt) {
        if (rawPin == null || salt == null) {
            throw new IllegalArgumentException("PIN and salt must not be null.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String input = salt + ":" + rawPin;
            byte[] hashed = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable.", e);
        }
    }

    /**
     * Verifies a raw PIN against a stored salt and SHA-256 hash in constant time.
     */
    public static boolean verifyPin(String rawPin, String salt, String expectedHash) {
        if (rawPin == null || salt == null || expectedHash == null) {
            return false;
        }
        String computedHash = hashPin(rawPin, salt);
        return MessageDigest.isEqual(
                computedHash.getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Generates a unique human-readable transaction reference number.
     */
    public static String generateReferenceNumber() {
        String timestamp = LocalDateTime.now().format(REF_TIME_FORMAT);
        int randomSuffix = 1000 + RANDOM.nextInt(9000);
        return "TXN" + timestamp + randomSuffix;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

