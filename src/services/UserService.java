package services;

import dao.UserDAO;
import models.User;
import utils.InputHelper;
import java.sql.Connection;

/**
 * UserService class handles business logic for User operations
 * Acts as an intermediary between the UI and DAO layers
 */
public class UserService {
    
    private UserDAO userDAO;
    private User currentUser;
    
    public UserService(Connection connection) {
        this.userDAO = new UserDAO(connection);
        this.currentUser = null;
    }
    
    /**
     * Register a new user
     * @return true if registration successful, false otherwise
     */
    public boolean registerUser() {
        InputHelper.displayHeader("User Registration");
        
        try {
            // Get user input
            String username = InputHelper.getNonEmptyString("Enter username: ");
            
            // Check if username already exists
            if (userDAO.usernameExists(username)) {
                InputHelper.displayError("Username already exists! Please choose a different username.");
                return false;
            }
            
            String email = InputHelper.getEmail("Enter email: ");
            
            // Check if email already exists
            if (userDAO.emailExists(email)) {
                InputHelper.displayError("Email already exists! Please use a different email.");
                return false;
            }
            
            String password = InputHelper.getPassword("Enter password (min 4 characters): ");
            String confirmPassword = InputHelper.getPassword("Confirm password: ");
            
            // Validate password confirmation
            if (!password.equals(confirmPassword)) {
                InputHelper.displayError("Passwords do not match! Please try again.");
                return false;
            }
            
            String fullName = InputHelper.getNonEmptyString("Enter full name: ");
            
            // Create user object
            User user = new User(username, email, password, fullName);
            
            // Save user to database
            int userId = userDAO.createUser(user);
            
            if (userId > 0) {
                InputHelper.displaySuccess("User registered successfully!");
                InputHelper.displayInfo("Your User ID is: " + userId);
                InputHelper.displayInfo("You can now login with your username and password.");
                return true;
            } else {
                InputHelper.displayError("Failed to register user. Please try again.");
                return false;
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred during registration: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Login user with credentials
     * @return true if login successful, false otherwise
     */
    public boolean loginUser() {
        InputHelper.displayHeader("User Login");
        
        try {
            String username = InputHelper.getNonEmptyString("Enter username: ");
            String password = InputHelper.getPassword("Enter password: ");
            
            // Authenticate user
            User user = userDAO.findUserByCredentials(username, password);
            
            if (user != null) {
                this.currentUser = user;
                InputHelper.displaySuccess("Login successful! Welcome, " + user.getFullName() + "!");
                return true;
            } else {
                InputHelper.displayError("Invalid username or password. Please try again.");
                return false;
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred during login: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Logout current user
     */
    public void logoutUser() {
        if (currentUser != null) {
            InputHelper.displayInfo("Goodbye, " + currentUser.getFullName() + "!");
            this.currentUser = null;
        }
    }
    
    /**
     * Display current user profile
     */
    public void displayUserProfile() {
        if (currentUser != null) {
            currentUser.displayProfile();
        } else {
            InputHelper.displayError("No user is currently logged in.");
        }
    }
    
    /**
     * Update user profile information
     * @return true if update successful, false otherwise
     */
    public boolean updateUserProfile() {
        if (currentUser == null) {
            InputHelper.displayError("No user is currently logged in.");
            return false;
        }
        
        InputHelper.displayHeader("Update Profile");
        
        try {
            // Display current information
            System.out.println("Current Information:");
            System.out.println("Username: " + currentUser.getUsername());
            System.out.println("Email: " + currentUser.getEmail());
            System.out.println("Full Name: " + currentUser.getFullName());
            
            InputHelper.displaySeparator();
            
            // Get updated information
            String newEmail = InputHelper.getEmail("Enter new email (current: " + currentUser.getEmail() + "): ");
            String newFullName = InputHelper.getNonEmptyString("Enter new full name (current: " + currentUser.getFullName() + "): ");
            
            // Check if email is already used by another user
            User existingUser = userDAO.findUserByEmail(newEmail);
            if (existingUser != null && existingUser.getUserId() != currentUser.getUserId()) {
                InputHelper.displayError("Email is already used by another user!");
                return false;
            }
            
            // Update user object
            currentUser.setEmail(newEmail);
            currentUser.setFullName(newFullName);
            
            // Update in database
            boolean success = userDAO.updateUser(currentUser);
            
            if (success) {
                InputHelper.displaySuccess("Profile updated successfully!");
                return true;
            } else {
                InputHelper.displayError("Failed to update profile. Please try again.");
                return false;
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while updating profile: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Change user password
     * @return true if password change successful, false otherwise
     */
    public boolean changePassword() {
        if (currentUser == null) {
            InputHelper.displayError("No user is currently logged in.");
            return false;
        }
        
        InputHelper.displayHeader("Change Password");
        
        try {
            String currentPassword = InputHelper.getPassword("Enter current password: ");
            
            // Verify current password
            if (!currentPassword.equals(currentUser.getPassword())) {
                InputHelper.displayError("Current password is incorrect!");
                return false;
            }
            
            String newPassword = InputHelper.getPassword("Enter new password (min 4 characters): ");
            String confirmPassword = InputHelper.getPassword("Confirm new password: ");
            
            // Validate password confirmation
            if (!newPassword.equals(confirmPassword)) {
                InputHelper.displayError("New passwords do not match!");
                return false;
            }
            
            // Update password
            currentUser.setPassword(newPassword);
            boolean success = userDAO.updateUser(currentUser);
            
            if (success) {
                InputHelper.displaySuccess("Password changed successfully!");
                return true;
            } else {
                InputHelper.displayError("Failed to change password. Please try again.");
                return false;
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while changing password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get current logged-in user
     * @return Current user object, or null if no user is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if a user is currently logged in
     * @return true if user is logged in, false otherwise
     */
    public boolean isUserLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return User object if found, null otherwise
     */
    public User getUserById(int userId) {
        try {
            return userDAO.findUserById(userId);
        } catch (Exception e) {
            InputHelper.displayError("Error retrieving user: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Validate user credentials without logging in
     * @param username Username
     * @param password Password
     * @return true if credentials are valid, false otherwise
     */
    public boolean validateCredentials(String username, String password) {
        try {
            User user = userDAO.findUserByCredentials(username, password);
            return user != null;
        } catch (Exception e) {
            InputHelper.displayError("Error validating credentials: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Display user menu options
     */
    public void displayUserMenu() {
        InputHelper.displayHeader("User Menu");
        System.out.println("1. View Profile");
        System.out.println("2. Update Profile");
        System.out.println("3. Change Password");
        System.out.println("4. Back to Main Menu");
        InputHelper.displaySeparator();
    }
    
    /**
     * Handle user menu selection
     * @param choice Menu choice
     * @return true to continue, false to go back
     */
    public boolean handleUserMenuChoice(int choice) {
        switch (choice) {
            case 1:
                displayUserProfile();
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 2:
                updateUserProfile();
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 3:
                changePassword();
                InputHelper.waitForEnter("Press Enter to continue...");
                return true;
                
            case 4:
                return false;
                
            default:
                InputHelper.displayError("Invalid choice. Please try again.");
                return true;
        }
    }
}
