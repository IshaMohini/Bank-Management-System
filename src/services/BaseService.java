package services;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstract base service providing centralized JDBC transaction management
 * (commit on success, rollback on failure) for all banking services.
 */
public abstract class BaseService {

    @FunctionalInterface
    protected interface SqlWork<T> {
        T execute(Connection conn) throws SQLException;
    }

    /**
     * Executes database operations atomically inside a single JDBC transaction.
     * Commits if all queries succeed; rolls back automatically on any error.
     */
    protected <T> T executeInTransaction(SqlWork<T> work) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            T result = work.execute(conn);
            conn.commit();
            return result;
        } catch (SQLException | RuntimeException ex) {
            rollbackQuietly(conn);
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // Connection may already be closed or broken
                }
                try {
                    conn.close();
                } catch (SQLException ignored) {
                    // Ignore close errors
                }
            }
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback warning: " + rollbackEx.getMessage());
            }
        }
    }
}

