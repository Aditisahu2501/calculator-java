package calculator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Calculator {

    // ─── Core Operations ───────────────────────────────────────────────────────

    public double add(double a, double b) { return a + b; }
    public double subtract(double a, double b) { return a - b; }
    public double multiply(double a, double b) { return a * b; }

    public double divide(double a, double b) {
        if (b == 0) throw new ArithmeticException("Cannot divide by zero.");
        return a / b;
    }

    public double modulus(double a, double b) {
        if (b == 0) throw new ArithmeticException("Cannot modulus by zero.");
        return a % b;
    }

    public double power(double base, double exp) { return Math.pow(base, exp); }

    // ─── Perform & Save ────────────────────────────────────────────────────────

    public double calculate(double a, String operator, double b) {
        double result = switch (operator) {
            case "+" -> add(a, b);
            case "-" -> subtract(a, b);
            case "*" -> multiply(a, b);
            case "/" -> divide(a, b);
            case "%" -> modulus(a, b);
            case "^" -> power(a, b);
            default  -> throw new IllegalArgumentException("Unknown operator: " + operator);
        };

        saveToHistory(a, operator, b, result);
        return result;
    }

    // ─── MySQL History ─────────────────────────────────────────────────────────

    private void saveToHistory(double a, String operator, double b, double result) {
        String sql = "INSERT INTO calculation_history (operand1, operator, operand2, result) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, a);
            ps.setString(2, operator);
            ps.setDouble(3, b);
            ps.setDouble(4, result);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Warning: Could not save to history. " + e.getMessage());
        }
    }

    public void printHistory() {
        String sql = "SELECT * FROM calculation_history ORDER BY calculated_at DESC LIMIT 20";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║                   CALCULATION HISTORY (Last 20)             ║");
            System.out.println("╠════╦══════════╦══════════╦══════════╦══════════╦════════════╣");
            System.out.printf( "║ %-2s ║ %-8s ║ %-8s ║ %-8s ║ %-8s ║ %-10s ║%n",
                    "ID", "Num1", "Op", "Num2", "Result", "Date/Time");
            System.out.println("╠════╬══════════╬══════════╬══════════╬══════════╬════════════╣");

            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;
                System.out.printf("║ %-2d ║ %-8.2f ║ %-8s ║ %-8.2f ║ %-8.2f ║ %-10s ║%n",
                        rs.getInt("id"),
                        rs.getDouble("operand1"),
                        rs.getString("operator"),
                        rs.getDouble("operand2"),
                        rs.getDouble("result"),
                        rs.getTimestamp("calculated_at").toString().substring(0, 16));
            }

            if (!hasRows) {
                System.out.println("║              No history found yet.                          ║");
            }

            System.out.println("╚════╩══════════╩══════════╩══════════╩══════════╩════════════╝\n");

        } catch (SQLException e) {
            System.out.println("Error fetching history: " + e.getMessage());
        }
    }

    public void clearHistory() {
        String sql = "DELETE FROM calculation_history";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int rows = ps.executeUpdate();
            System.out.println("Cleared " + rows + " record(s) from history.\n");

        } catch (SQLException e) {
            System.out.println("Error clearing history: " + e.getMessage());
        }
    }
}
