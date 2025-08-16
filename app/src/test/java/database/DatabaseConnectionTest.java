package database;

import io.github.cdimascio.dotenv.Dotenv;
import org.example.database.DatabaseConnection;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.sql.*;

public class DatabaseConnectionTest {
    /**
     * Creates a {@link DatabaseConnection} with invalid credentials
     * Tests that a {@link RuntimeException} is thrown
     */
    @Test void testWrongCredentialsThrowException() {
        Assertions.assertThrows(RuntimeException.class, () -> {
            DatabaseConnection databaseConnection = new DatabaseConnection("fake-url.com", "fake-user", "fake-pass");
        });
    }


    /**
     * Creates a {@link DatabaseConnection} with Ambulo's database credentials (valid credentials)
     * Tests that a {@link Connection} object is created
     * TODO: Check if it is good practice to test this (as it could fail randomly if server goes down or similar)
     */
    @Test void testCorrectCredentialsCreateConnection() {
        Dotenv dotenv = Dotenv.load();
        String url = dotenv.get("DB_URL");
        String user = dotenv.get("DB_USERNAME");
        String pass = dotenv.get("DB_PASSWORD");
        DatabaseConnection databaseConnection = new DatabaseConnection(url, user, pass);
        Assertions.assertNotNull(databaseConnection.getConnection());
    }
}
