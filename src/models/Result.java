package models;

import java.time.LocalDateTime;

/**
 * Result model class representing a user's quiz attempt result
 * Stores score, timing, and performance data
 */
public class Result {
    
    private int resultId;
    private int userId;
    private int quizId;
    private int score;
    private int totalQuestions;
    private int correctAnswers;
    private int wrongAnswers;
    private double percentage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int timeTaken; // Time taken in seconds
    private String status; // COMPLETED, INCOMPLETE, TIMEOUT
    
    // Default constructor
    public Result() {}
    
    // Constructor for new result creation
    public Result(int userId, int quizId, int totalQuestions) {
        this.userId = userId;
        this.quizId = quizId;
        this.totalQuestions = totalQuestions;
        this.score = 0;
        this.correctAnswers = 0;
        this.wrongAnswers = 0;
        this.percentage = 0.0;
        this.startTime = LocalDateTime.now();
        this.status = "INCOMPLETE";
    }
    
    // Constructor with all fields (for database retrieval)
    public Result(int resultId, int userId, int quizId, int score, int totalQuestions,
                 int correctAnswers, int wrongAnswers, double percentage,
                 LocalDateTime startTime, LocalDateTime endTime, int timeTaken, String status) {
        this.resultId = resultId;
        this.userId = userId;
        this.quizId = quizId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
        this.percentage = percentage;
        this.startTime = startTime;
        this.endTime = endTime;
        this.timeTaken = timeTaken;
        this.status = status;
    }
    
    // Getters and Setters
    public int getResultId() {
        return resultId;
    }
    
    public void setResultId(int resultId) {
        this.resultId = resultId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getQuizId() {
        return quizId;
    }
    
    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }
    
    public int getScore() {
        return score;
    }
    
    public void setScore(int score) {
        this.score = score;
    }
    
    public int getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public int getCorrectAnswers() {
        return correctAnswers;
    }
    
    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }
    
    public int getWrongAnswers() {
        return wrongAnswers;
    }
    
    public void setWrongAnswers(int wrongAnswers) {
        this.wrongAnswers = wrongAnswers;
    }
    
    public double getPercentage() {
        return percentage;
    }
    
    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public int getTimeTaken() {
        return timeTaken;
    }
    
    public void setTimeTaken(int timeTaken) {
        this.timeTaken = timeTaken;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "Result{" +
                "resultId=" + resultId +
                ", userId=" + userId +
                ", quizId=" + quizId +
                ", score=" + score +
                ", correctAnswers=" + correctAnswers +
                ", wrongAnswers=" + wrongAnswers +
                ", percentage=" + percentage +
                ", status='" + status + '\'' +
                '}';
    }
    
    /**
     * Calculate and update percentage based on correct answers
     */
    public void calculatePercentage() {
        if (totalQuestions > 0) {
            this.percentage = (double) correctAnswers / totalQuestions * 100;
        } else {
            this.percentage = 0.0;
        }
    }
    
    /**
     * Complete the quiz attempt and calculate final results
     */
    public void completeQuiz() {
        this.endTime = LocalDateTime.now();
        this.status = "COMPLETED";
        calculatePercentage();
        
        // Calculate time taken in seconds
        if (startTime != null && endTime != null) {
            this.timeTaken = (int) java.time.Duration.between(startTime, endTime).getSeconds();
        }
    }
    
    /**
     * Display result summary in a formatted way
     */
    public void displayResult() {
        System.out.println("\n=== QUIZ RESULT ===");
        System.out.println("Result ID: " + resultId);
        System.out.println("Quiz ID: " + quizId);
        System.out.println("Total Questions: " + totalQuestions);
        System.out.println("Correct Answers: " + correctAnswers);
        System.out.println("Wrong Answers: " + wrongAnswers);
        System.out.println("Score: " + score + " points");
        System.out.println("Percentage: " + String.format("%.2f", percentage) + "%");
        System.out.println("Time Taken: " + formatTime(timeTaken));
        System.out.println("Status: " + status);
        System.out.println("Completed: " + (endTime != null ? endTime : "Not completed"));
        
        // Performance feedback
        if (percentage >= 90) {
            System.out.println("🏆 Excellent performance!");
        } else if (percentage >= 75) {
            System.out.println("👍 Good job!");
        } else if (percentage >= 60) {
            System.out.println("👌 Not bad, keep practicing!");
        } else {
            System.out.println("📚 Keep studying and try again!");
        }
        
        System.out.println("==================");
    }
    
    /**
     * Format time in seconds to readable format
     * @param seconds Time in seconds
     * @return Formatted time string
     */
    private String formatTime(int seconds) {
        if (seconds < 60) {
            return seconds + " seconds";
        } else if (seconds < 3600) {
            int minutes = seconds / 60;
            int remainingSeconds = seconds % 60;
            return minutes + " minutes " + remainingSeconds + " seconds";
        } else {
            int hours = seconds / 3600;
            int minutes = (seconds % 3600) / 60;
            int remainingSeconds = seconds % 60;
            return hours + " hours " + minutes + " minutes " + remainingSeconds + " seconds";
        }
    }
    
    /**
     * Get grade based on percentage
     * @return Grade as string (A, B, C, D, F)
     */
    public String getGrade() {
        if (percentage >= 90) return "A";
        else if (percentage >= 80) return "B";
        else if (percentage >= 70) return "C";
        else if (percentage >= 60) return "D";
        else return "F";
    }
}
