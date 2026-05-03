package blooddonor.db;

import blooddonor.exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — Singleton JDBC Connection Manager.
 *
 * OOP Concepts:
 *   - Singleton Design Pattern (only one instance per JVM)
 *   - Encapsulation (connection object hidden from callers)
 *
 * JDBC: Connects Java to MySQL using the mysql-connector-j driver.
 */
public class DBConnection {

    // ── Edit these to match your MySQL setup ──────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "blood_donor_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "adad2233";           // ← set your MySQL password

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    // ── Singleton instance ────────────────────────────────────────
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() throws DatabaseException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("  [DB] Connected to MySQL: " + DATABASE);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException(
                "MySQL JDBC driver not found. Add mysql-connector-j.jar to classpath.", e);
        } catch (SQLException e) {
            throw new DatabaseException(
                "Cannot connect to database. Check host/user/password in DBConnection.java.", e);
        }
    }

    /** Returns the singleton instance, creating it on first call. */
    public static DBConnection getInstance() throws DatabaseException {
        if (instance == null || !isConnected()) {
            instance = new DBConnection();
        }
        return instance;
    }

    private static boolean isConnected() {
        try {
            return instance != null
                && instance.connection != null
                && !instance.connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /** Returns the open JDBC Connection. */
    public Connection getConnection() {
        return connection;
    }

    /** Closes the connection gracefully — call on application exit. */
    public static void close() {
        try {
            if (instance != null && instance.connection != null
                    && !instance.connection.isClosed()) {
                instance.connection.close();
                System.out.println("  [DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("  [DB] Error closing connection: " + e.getMessage());
        }
    }
}
