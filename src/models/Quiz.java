package models;

import java.time.LocalDateTime;

/**
 * Quiz model class representing a quiz in the system
 * Contains quiz metadata and configuration
 */
public class Quiz {
    
    private int quizId;
    private String title;
    private String description;
    private int createdBy; // User ID who created the quiz
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isActive;
    private int timeLimit; // Time limit in minutes (0 = no limit)
    private int totalQuestions;
    private String difficulty; // EASY, MEDIUM, HARD
    
    // Default constructor
    public Quiz() {}
    
    // Constructor for new quiz creation
    public Quiz(String title, String description, int createdBy, int timeLimit, String difficulty) {
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.timeLimit = timeLimit;
        this.difficulty = difficulty;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.totalQuestions = 0;
    }
    
    // Constructor with all fields (for database retrieval)
    public Quiz(int quizId, String title, String description, int createdBy,
                LocalDateTime createdAt, LocalDateTime updatedAt, boolean isActive,
                int timeLimit, int totalQuestions, String difficulty) {
        this.quizId = quizId;
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.isActive = isActive;
        this.timeLimit = timeLimit;
        this.totalQuestions = totalQuestions;
        this.difficulty = difficulty;
    }
    
    // Getters and Setters
    public int getQuizId() {
        return quizId;
    }
    
    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public int getTimeLimit() {
        return timeLimit;
    }
    
    public void setTimeLimit(int timeLimit) {
        this.timeLimit = timeLimit;
    }
    
    public int getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    
    @Override
    public String toString() {
        return "Quiz{" +
                "quizId=" + quizId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", createdBy=" + createdBy +
                ", createdAt=" + createdAt +
                ", isActive=" + isActive +
                ", timeLimit=" + timeLimit +
                ", totalQuestions=" + totalQuestions +
                ", difficulty='" + difficulty + '\'' +
                '}';
    }
    
    /**
     * Display quiz information in a formatted way
     */
    public void displayQuizInfo() {
        System.out.println("\n=== QUIZ INFORMATION ===");
        System.out.println("Quiz ID: " + quizId);
        System.out.println("Title: " + title);
        System.out.println("Description: " + description);
        System.out.println("Difficulty: " + difficulty);
        System.out.println("Total Questions: " + totalQuestions);
        System.out.println("Time Limit: " + (timeLimit > 0 ? timeLimit + " minutes" : "No limit"));
        System.out.println("Status: " + (isActive ? "Active" : "Inactive"));
        System.out.println("Created: " + createdAt.toLocalDate());
        System.out.println("========================");
    }
}
