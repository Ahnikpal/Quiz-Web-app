package utils;

import java.util.Scanner;

/**
 * InputHelper utility class provides methods for safe user input handling
 * Includes validation and error handling for different input types
 */
public class InputHelper {
    
    private static Scanner scanner = new Scanner(System.in);
    
    /**
     * Private constructor to prevent instantiation
     */
    private InputHelper() {}
    
    /**
     * Get string input from user with prompt
     * @param prompt Message to display to user
     * @return User input as string
     */
    public static String getString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    /**
     * Get non-empty string input from user
     * @param prompt Message to display to user
     * @return Non-empty user input as string
     */
    public static String getNonEmptyString(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("❌ Input cannot be empty. Please try again.");
            }
        } while (input.isEmpty());
        return input;
    }
    
    /**
     * Get integer input from user with validation
     * @param prompt Message to display to user
     * @return Valid integer input
     */
    public static int getInt(String prompt) {
        int value;
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                value = Integer.parseInt(input);
                break;
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid number format. Please enter a valid integer.");
            }
        }
        return value;
    }
    
    /**
     * Get integer input within a specific range
     * @param prompt Message to display to user
     * @param min Minimum allowed value (inclusive)
     * @param max Maximum allowed value (inclusive)
     * @return Valid integer within range
     */
    public static int getIntInRange(String prompt, int min, int max) {
        int value;
        while (true) {
            value = getInt(prompt);
            if (value >= min && value <= max) {
                break;
            } else {
                System.out.println("❌ Please enter a number between " + min + " and " + max + ".");
            }
        }
        return value;
    }
    
    /**
     * Get double input from user with validation
     * @param prompt Message to display to user
     * @return Valid double input
     */
    public static double getDouble(String prompt) {
        double value;
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                value = Double.parseDouble(input);
                break;
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid number format. Please enter a valid decimal number.");
            }
        }
        return value;
    }
    
    /**
     * Get yes/no confirmation from user
     * @param prompt Message to display to user
     * @return true for yes, false for no
     */
    public static boolean getConfirmation(String prompt) {
        String input;
        while (true) {
            System.out.print(prompt + " (y/n): ");
            input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            } else {
                System.out.println("❌ Please enter 'y' for yes or 'n' for no.");
            }
        }
    }
    
    /**
     * Get email input with basic validation
     * @param prompt Message to display to user
     * @return Valid email address
     */
    public static String getEmail(String prompt) {
        String email;
        while (true) {
            email = getNonEmptyString(prompt);
            if (isValidEmail(email)) {
                break;
            } else {
                System.out.println("❌ Invalid email format. Please enter a valid email address.");
            }
        }
        return email;
    }
    
    /**
     * Get password input (visible for simplicity in console app)
     * @param prompt Message to display to user
     * @return Password string
     */
    public static String getPassword(String prompt) {
        String password;
        while (true) {
            password = getNonEmptyString(prompt);
            if (password.length() >= 4) {
                break;
            } else {
                System.out.println("❌ Password must be at least 4 characters long.");
            }
        }
        return password;
    }
    
    /**
     * Get multiple choice answer (A, B, C, or D)
     * @param prompt Message to display to user
     * @return Valid option (A, B, C, or D)
     */
    public static String getMultipleChoiceAnswer(String prompt) {
        String answer;
        while (true) {
            System.out.print(prompt);
            answer = scanner.nextLine().trim().toUpperCase();
            if (answer.equals("A") || answer.equals("B") || answer.equals("C") || answer.equals("D")) {
                break;
            } else {
                System.out.println("❌ Please enter A, B, C, or D.");
            }
        }
        return answer;
    }
    
    /**
     * Get difficulty level input
     * @param prompt Message to display to user
     * @return Valid difficulty (EASY, MEDIUM, HARD)
     */
    public static String getDifficulty(String prompt) {
        String difficulty;
        while (true) {
            System.out.print(prompt + " (EASY/MEDIUM/HARD): ");
            difficulty = scanner.nextLine().trim().toUpperCase();
            if (difficulty.equals("EASY") || difficulty.equals("MEDIUM") || difficulty.equals("HARD")) {
                break;
            } else {
                System.out.println("❌ Please enter EASY, MEDIUM, or HARD.");
            }
        }
        return difficulty;
    }
    
    /**
     * Wait for user to press Enter
     * @param message Message to display
     */
    public static void waitForEnter(String message) {
        System.out.println(message);
        scanner.nextLine();
    }
    
    /**
     * Clear console screen (works on most terminals)
     */
    public static void clearScreen() {
        try {
            // For Windows
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                // For Unix/Linux/Mac
                System.out.print("\033[2J\033[H");
            }
        } catch (Exception e) {
            // If clearing fails, just print some newlines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    /**
     * Display a formatted header
     * @param title Header title
     */
    public static void displayHeader(String title) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("  " + title.toUpperCase());
        System.out.println("=".repeat(50));
    }
    
    /**
     * Display a formatted separator
     */
    public static void displaySeparator() {
        System.out.println("-".repeat(50));
    }
    
    /**
     * Display success message
     * @param message Success message
     */
    public static void displaySuccess(String message) {
        System.out.println("✅ " + message);
    }
    
    /**
     * Display error message
     * @param message Error message
     */
    public static void displayError(String message) {
        System.out.println("❌ " + message);
    }
    
    /**
     * Display info message
     * @param message Info message
     */
    public static void displayInfo(String message) {
        System.out.println("ℹ️  " + message);
    }
    
    /**
     * Display warning message
     * @param message Warning message
     */
    public static void displayWarning(String message) {
        System.out.println("⚠️  " + message);
    }
    
    /**
     * Basic email validation
     * @param email Email to validate
     * @return true if email format is valid, false otherwise
     */
    private static boolean isValidEmail(String email) {
        return email != null && 
               email.contains("@") && 
               email.contains(".") && 
               email.length() > 5 &&
               email.indexOf("@") > 0 &&
               email.lastIndexOf(".") > email.indexOf("@");
    }
    
    /**
     * Close the scanner (call this when application exits)
     */
    public static void closeScanner() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
