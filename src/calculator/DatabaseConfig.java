package calculator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {

    private static final String URL      = "jdbc:mysql://localhost:3306/calculator_db";
    private static final String USER     = "root";           // your MySQL username
    private static final String PASSWORD = "admin";  // your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {

        String baseURL = "jdbc:mysql://localhost:3306/";
        try (Connection conn = DriverManager.getConnection(baseURL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS calculator_db");
            System.out.println("Database ready.");

        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }

        String createTable = "CREATE TABLE IF NOT EXISTS calculation_history ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "operand1 DOUBLE NOT NULL, "
                + "operator VARCHAR(5) NOT NULL, "
                + "operand2 DOUBLE NOT NULL, "
                + "result DOUBLE NOT NULL, "
                + "calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(createTable);
            System.out.println("Table ready.\n");

        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        }
    }
}