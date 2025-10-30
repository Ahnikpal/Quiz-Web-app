import services.UserService;
import services.QuizService;
import services.ResultService;
import models.User;
import utils.InputHelper;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main class - Entry point for the Quiz Management System
 * Provides console-based menu interface for all system operations
 */
public class Main {
    
    private static Connection connection;
    private static UserService userService;
    private static QuizService quizService;
    private static ResultService resultService;
    
    public static void main(String[] args) {
        System.out.println("🎯 Welcome to Quiz Management System!");
        System.out.println("=====================================");
        
        // Initialize database connection
        if (!initializeDatabase()) {
            System.err.println("❌ Failed to initialize database connection. Exiting...");
            return;
        }
        
        // Initialize services
        initializeServices();
        
        // Display welcome message
        displayWelcomeMessage();
        
        // Main application loop
        boolean running = true;
        while (running) {
            try {
                if (userService.isUserLoggedIn()) {
                    running = handleLoggedInMenu();
                } else {
                    running = handleMainMenu();
                }
            } catch (Exception e) {
                InputHelper.displayError("An unexpected error occurred: " + e.getMessage());
                InputHelper.waitForEnter("Press Enter to continue...");
            }
        }
        
        // Cleanup and exit
        cleanup();
        System.out.println("👋 Thank you for using Quiz Management System!");
    }
    
    /**
     * Initialize database connection
     * @return true if successful, false otherwise
     */
    private static boolean initializeDatabase() {
        try {
            connection = DatabaseConnection.getConnection();
            return DatabaseConnection.testConnection();
        } catch (SQLException e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Initialize all services
     */
    private static void initializeServices() {
        userService = new UserService(connection);
        quizService = new QuizService(connection);
        resultService = new ResultService(connection);
    }
    
    /**
     * Display welcome message and system information
     */
    private static void displayWelcomeMessage() {
        InputHelper.displayHeader("Quiz Management System");
        System.out.println("📚 Features Available:");
        System.out.println("   • User Registration & Login");
        System.out.println("   • Create & Manage Quizzes");
        System.out.println("   • Take Interactive Quizzes");
        System.out.println("   • View Results & Statistics");
        System.out.println("   • Leaderboards & Performance Tracking");
        InputHelper.displaySeparator();
    }
    
    /**
     * Handle main menu (when user is not logged in)
     * @return true to continue, false to exit
     */
    private static boolean handleMainMenu() {
        InputHelper.displayHeader("Main Menu");
        System.out.println("1️⃣  Register User");
        System.out.println("2️⃣  Login");
        System.out.println("3️⃣  Browse Quizzes (Guest)");
        System.out.println("4️⃣  View Quiz Leaderboard");
        System.out.println("5️⃣  Exit");
        InputHelper.displaySeparator();
        
        int choice = InputHelper.getIntInRange("Enter your choice (1-5): ", 1, 5);
        
        switch (choice) {
            case 1:
                userService.registerUser();
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 2:
                if (userService.loginUser()) {
                    InputHelper.waitForEnter("Press Enter to continue...");
                }
                return true;
                
            case 3:
                quizService.displayAllQuizzes();
                
                // Allow guest to view quiz details
                boolean viewDetails = InputHelper.getConfirmation("Would you like to view details of a specific quiz?");
                if (viewDetails) {
                    int quizId = InputHelper.getInt("Enter Quiz ID: ");
                    quizService.displayQuizDetails(quizId);
                }
                
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 4:
                int quizId = InputHelper.getInt("Enter Quiz ID to view leaderboard: ");
                resultService.displayQuizLeaderboard(quizId);
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 5:
                return false;
                
            default:
                InputHelper.displayError("Invalid choice. Please try again.");
                return true;
        }
    }
    
    /**
     * Handle logged-in user menu
     * @return true to continue, false to exit
     */
    private static boolean handleLoggedInMenu() {
        User currentUser = userService.getCurrentUser();
        
        InputHelper.displayHeader("Welcome, " + currentUser.getFullName() + "!");
        System.out.println("1️⃣  Take Quiz");
        System.out.println("2️⃣  Create Quiz");
        System.out.println("3️⃣  My Quizzes");
        System.out.println("4️⃣  My Results");
        System.out.println("5️⃣  Browse All Quizzes");
        System.out.println("6️⃣  Search Quizzes");
        System.out.println("7️⃣  User Profile");
        System.out.println("8️⃣  Logout");
        System.out.println("9️⃣  Exit");
        InputHelper.displaySeparator();
        
        int choice = InputHelper.getIntInRange("Enter your choice (1-9): ", 1, 9);
        
        switch (choice) {
            case 1:
                return handleTakeQuiz();
                
            case 2:
                quizService.createQuiz(currentUser);
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 3:
                return handleMyQuizzes();
                
            case 4:
                return handleMyResults();
                
            case 5:
                return handleBrowseQuizzes();
                
            case 6:
                quizService.searchQuizzes();
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 7:
                return handleUserProfile();
                
            case 8:
                userService.logoutUser();
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 9:
                return false;
                
            default:
                InputHelper.displayError("Invalid choice. Please try again.");
                return true;
        }
    }
    
    /**
     * Handle take quiz functionality
     * @return true to continue
     */
    private static boolean handleTakeQuiz() {
        quizService.displayAllQuizzes();
        
        int quizId = InputHelper.getInt("Enter Quiz ID to take (0 to cancel): ");
        if (quizId == 0) {
            return true;
        }
        
        // Validate quiz
        if (!quizService.isQuizValidForTaking(quizId)) {
            InputHelper.waitForEnter("Press Enter to continue...");
            return true;
        }
        
        // Check if user has already taken this quiz
        User currentUser = userService.getCurrentUser();
        boolean hasTaken = resultService.hasUserTakenQuiz(currentUser.getUserId(), quizId);
        
        if (hasTaken) {
            InputHelper.displayWarning("You have already taken this quiz.");
            boolean retake = InputHelper.getConfirmation("Would you like to take it again?");
            if (!retake) {
                return true;
            }
        }
        
        // Take the quiz
        resultService.takeQuiz(quizId, currentUser);
        InputHelper.waitForEnter("Press Enter to continue...");
        return true;
    }
    
    /**
     * Handle my quizzes functionality
     * @return true to continue
     */
    private static boolean handleMyQuizzes() {
        User currentUser = userService.getCurrentUser();
        quizService.displayMyQuizzes(currentUser);
        
        boolean continueMenu = true;
        while (continueMenu) {
            System.out.println("\nOptions:");
            System.out.println("1. Add questions to a quiz");
            System.out.println("2. View quiz details");
            System.out.println("3. Delete a quiz");
            System.out.println("4. Back to main menu");
            
            int choice = InputHelper.getIntInRange("Enter your choice (1-4): ", 1, 4);
            
            switch (choice) {
                case 1:
                    int quizId = InputHelper.getInt("Enter Quiz ID to add questions: ");
                    var quiz = quizService.getQuizById(quizId);
                    if (quiz != null && quiz.getCreatedBy() == currentUser.getUserId()) {
                        quizService.addQuestionsToQuiz(quiz);
                    } else {
                        InputHelper.displayError("Quiz not found or you don't have permission.");
                    }
                    break;
                    
                case 2:
                    int detailQuizId = InputHelper.getInt("Enter Quiz ID to view details: ");
                    quizService.displayQuizDetails(detailQuizId);
                    break;
                    
                case 3:
                    int deleteQuizId = InputHelper.getInt("Enter Quiz ID to delete: ");
                    quizService.deleteQuiz(deleteQuizId, currentUser);
                    break;
                    
                case 4:
                    continueMenu = false;
                    break;
            }
            
            if (continueMenu) {
                InputHelper.waitForEnter("Press Enter to continue...");
            }
        }
        
        return true;
    }
    
    /**
     * Handle my results functionality
     * @return true to continue
     */
    private static boolean handleMyResults() {
        User currentUser = userService.getCurrentUser();
        resultService.displayUserResults(currentUser);
        
        boolean viewDetails = InputHelper.getConfirmation("Would you like to view details of a specific result?");
        if (viewDetails) {
            int resultId = InputHelper.getInt("Enter Result ID: ");
            resultService.displayResultDetails(resultId, currentUser);
        }
        
        InputHelper.waitForEnter("Press Enter to continue...");
        return true;
    }
    
    /**
     * Handle browse quizzes functionality
     * @return true to continue
     */
    private static boolean handleBrowseQuizzes() {
        quizService.displayAllQuizzes();
        
        boolean continueMenu = true;
        while (continueMenu) {
            System.out.println("\nOptions:");
            System.out.println("1. View quiz details");
            System.out.println("2. Take a quiz");
            System.out.println("3. View quiz leaderboard");
            System.out.println("4. Back to main menu");
            
            int choice = InputHelper.getIntInRange("Enter your choice (1-4): ", 1, 4);
            
            switch (choice) {
                case 1:
                    int quizId = InputHelper.getInt("Enter Quiz ID to view details: ");
                    quizService.displayQuizDetails(quizId);
                    break;
                    
                case 2:
                    return handleTakeQuiz();
                    
                case 3:
                    int leaderboardQuizId = InputHelper.getInt("Enter Quiz ID to view leaderboard: ");
                    resultService.displayQuizLeaderboard(leaderboardQuizId);
                    break;
                    
                case 4:
                    continueMenu = false;
                    break;
            }
            
            if (continueMenu) {
                InputHelper.waitForEnter("Press Enter to continue...");
            }
        }
        
        return true;
    }
    
    /**
     * Handle user profile functionality
     * @return true to continue
     */
    private static boolean handleUserProfile() {
        boolean continueMenu = true;
        
        while (continueMenu) {
            userService.displayUserMenu();
            int choice = InputHelper.getIntInRange("Enter your choice (1-4): ", 1, 4);
            continueMenu = userService.handleUserMenuChoice(choice);
        }
        
        return true;
    }
    
    /**
     * Cleanup resources before exit
     */
    private static void cleanup() {
        try {
            InputHelper.closeScanner();
            DatabaseConnection.closeConnection();
        } catch (Exception e) {
            System.err.println("❌ Error during cleanup: " + e.getMessage());
        }
    }
}
