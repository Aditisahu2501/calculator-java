package calculator;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Initialize DB and table
        DatabaseConfig.initializeDatabase();

        Calculator calc = new Calculator();
        Scanner scanner = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   Java Console Calculator + MySQL    ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> performCalculation(scanner, calc);
                case "2" -> calc.printHistory();
                case "3" -> {
                    System.out.print("Are you sure you want to clear all history? (yes/no): ");
                    String confirm = scanner.nextLine().trim();
                    if (confirm.equalsIgnoreCase("yes")) calc.clearHistory();
                    else System.out.println("Cancelled.\n");
                }
                case "4" -> {
                    System.out.println("\nGoodbye! All your calculations are saved. 👋\n");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please enter 1–4.\n");
            }
        }

        scanner.close();
    }

    // ─── Menu ─────────────────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println("┌──────────────────────────────┐");
        System.out.println("│           MAIN MENU          │");
        System.out.println("├──────────────────────────────┤");
        System.out.println("│  1. Perform Calculation      │");
        System.out.println("│  2. View History             │");
        System.out.println("│  3. Clear History            │");
        System.out.println("│  4. Exit                     │");
        System.out.println("└──────────────────────────────┘");
    }

    // ─── Calculation Flow ──────────────────────────────────────────────────────

    private static void performCalculation(Scanner scanner, Calculator calc) {
        System.out.println("\nAvailable operators:  +  -  *  /  %  ^");

        double num1 = readDouble(scanner, "Enter first number : ");
        String operator = readOperator(scanner);
        double num2 = readDouble(scanner, "Enter second number: ");

        try {
            double result = calc.calculate(num1, operator, num2);
            System.out.printf("%n  Result: %.2f %s %.2f = %.2f%n%n", num1, operator, num2, result);
        } catch (ArithmeticException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + "\n");
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("  Invalid number. Please try again.");
            }
        }
    }

    private static String readOperator(Scanner scanner) {
        String[] valid = {"+", "-", "*", "/", "%", "^"};
        while (true) {
            System.out.print("Enter operator      : ");
            String op = scanner.nextLine().trim();
            for (String v : valid) {
                if (v.equals(op)) return op;
            }
            System.out.println("  Invalid operator. Choose from: + - * / % ^");
        }
    }
}
