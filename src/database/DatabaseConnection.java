package database;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages MySQL JDBC connections for the Bank Management System.
 * Reads configuration from db.properties (or environment variables) with
 * safe defaults so credentials are never hardcoded across the application.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/bank_management_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    private static final String CONFIG_FILE = "db.properties";

    private static String dbUrl = DEFAULT_URL;
    private static String dbUsername = DEFAULT_USER;
    private static String dbPassword = DEFAULT_PASSWORD;
    private static boolean initialized = false;

    private DatabaseConnection() {
        // Prevent instantiation of utility class
    }

    /**
     * Loads MySQL connection properties once on startup.
     */
    private static synchronized void loadConfigurationIfNeeded() {
        if (initialized) {
            return;
        }
        reloadConfiguration();
        initialized = true;
    }

    /**
     * Reloads configuration from db.properties and environment variables.
     */
    public static synchronized void reloadConfiguration() {
        Properties props = new Properties();
        Path configPath = resolveConfigPath();

        if (configPath != null && Files.exists(configPath)) {
            try (FileInputStream fis = new FileInputStream(configPath.toFile())) {
                props.load(fis);
            } catch (IOException e) {
                System.err.println("Warning: Could not read " + configPath + ": " + e.getMessage());
            }
        }

        dbUrl = firstNonBlank(
                System.getenv("BANK_DB_URL"),
                props.getProperty("db.url"),
                DEFAULT_URL
        );
        dbUsername = firstNonBlank(
                System.getenv("BANK_DB_USER"),
                props.getProperty("db.username"),
                DEFAULT_USER
        );

        String envPass = System.getenv("BANK_DB_PASSWORD");
        if (envPass != null) {
            dbPassword = envPass;
        } else if (props.containsKey("db.password")) {
            dbPassword = props.getProperty("db.password", "");
        } else {
            dbPassword = DEFAULT_PASSWORD;
        }
    }

    /**
     * Returns a new JDBC Connection to the configured MySQL database.
     *
     * @return open SQL Connection
     * @throws SQLException if the JDBC driver is missing or connection fails
     */
    public static Connection getConnection() throws SQLException {
        loadConfigurationIfNeeded();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver (mysql-connector-j) not found on classpath. "
                            + "Please place mysql-connector-j JAR in the lib/ folder and include it when running.",
                    e
            );
        }

        return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
    }

    /**
     * Tests whether a connection can be established with the current settings.
     *
     * @throws SQLException if the connection fails
     */
    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (conn == null || !conn.isValid(3)) {
                throw new SQLException("Database connection is invalid or timed out.");
            }
        }
    }

    /**
     * Saves updated MySQL credentials to db.properties and reloads them.
     */
    public static synchronized void saveConfiguration(String url, String username, String password) throws IOException {
        Properties props = new Properties();
        props.setProperty("db.url", url.trim());
        props.setProperty("db.username", username.trim());
        props.setProperty("db.password", password == null ? "" : password);

        Path targetPath = Paths.get(CONFIG_FILE);
        try (FileOutputStream fos = new FileOutputStream(targetPath.toFile())) {
            props.store(fos, "MySQL Database Configuration for Bank Management System");
        }

        dbUrl = url.trim();
        dbUsername = username.trim();
        dbPassword = password == null ? "" : password;
        initialized = true;
    }

    public static String getDbUrl() {
        loadConfigurationIfNeeded();
        return dbUrl;
    }

    public static String getDbUsername() {
        loadConfigurationIfNeeded();
        return dbUsername;
    }

    private static Path resolveConfigPath() {
        Path direct = Paths.get(CONFIG_FILE);
        if (Files.exists(direct)) {
            return direct;
        }
        Path parent = Paths.get("..", CONFIG_FILE);
        if (Files.exists(parent)) {
            return parent;
        }
        return direct;
    }

    private static String firstNonBlank(String... candidates) {
        for (String value : candidates) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }
}

