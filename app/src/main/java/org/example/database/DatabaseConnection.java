package org.example.database;

import java.sql.*;

/**
 * Class that establishes a connection with Ambulo's Database
 * The Structure for this class was outlined by ChatGPT,
 * However this was modified to suit our project and implement .env file support.
 */
public class DatabaseConnection {
    /** Ambulo's Database connection session */
    private final Connection connection;

    /**
     * Constructor for Database Connection Class
     * Loads Ambulo's Supabase database credentials from our project's .env file and establishes a connection.
     * @param url Ambulo's Database Connection URL
     * @param username Ambulo's Database Connection username
     * @param password Ambulo's Database Connection Password
     */
    public DatabaseConnection(String url, String username, String password) {
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            this.connection = conn;
            // TODO: Delete me?
            System.out.println("Connected to database");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Getter for connection
     * @return The database connection object
     */
    public Connection getConnection() { return connection; }

}
