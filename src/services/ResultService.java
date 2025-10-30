package services;

import dao.ResultDAO;
import dao.QuizDAO;
import dao.QuestionDAO;
import models.Result;
import models.Quiz;
import models.Question;
import models.User;
import utils.InputHelper;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * ResultService class handles business logic for quiz taking and result management
 * Acts as an intermediary between the UI and DAO layers
 */
public class ResultService {
    
    private ResultDAO resultDAO;
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    
    public ResultService(Connection connection) {
        this.resultDAO = new ResultDAO(connection);
        this.quizDAO = new QuizDAO(connection);
        this.questionDAO = new QuestionDAO(connection);
    }
    
    /**
     * Take a quiz
     * @param quizId Quiz ID
     * @param currentUser Current user
     * @return Result object if quiz completed, null otherwise
     */
    public Result takeQuiz(int quizId, User currentUser) {
        if (currentUser == null) {
            InputHelper.displayError("You must be logged in to take a quiz.");
            return null;
        }
        
        try {
            // Get quiz and questions
            Quiz quiz = quizDAO.findQuizById(quizId);
            if (quiz == null) {
                InputHelper.displayError("Quiz not found.");
                return null;
            }
            
            List<Question> questions = questionDAO.getQuestionsForQuiz(quizId);
            if (questions.isEmpty()) {
                InputHelper.displayError("This quiz has no questions.");
                return null;
            }
            
            // Display quiz information
            InputHelper.displayHeader("Taking Quiz: " + quiz.getTitle());
            System.out.println("Description: " + quiz.getDescription());
            System.out.println("Difficulty: " + quiz.getDifficulty());
            System.out.println("Total Questions: " + questions.size());
            if (quiz.getTimeLimit() > 0) {
                System.out.println("Time Limit: " + quiz.getTimeLimit() + " minutes");
            }
            
            boolean startQuiz = InputHelper.getConfirmation("Are you ready to start the quiz?");
            if (!startQuiz) {
                InputHelper.displayInfo("Quiz cancelled.");
                return null;
            }
            
            // Create result object
            Result result = new Result(currentUser.getUserId(), quizId, questions.size());
            result.setStartTime(LocalDateTime.now());
            
            // Store user answers
            List<String> userAnswers = new ArrayList<>();
            int correctCount = 0;
            int totalScore = 0;
            
            InputHelper.clearScreen();
            InputHelper.displayHeader("Quiz in Progress");
            
            // Ask each question
            for (int i = 0; i < questions.size(); i++) {
                Question question = questions.get(i);
                
                System.out.println("\nQuestion " + (i + 1) + " of " + questions.size());
                question.displayQuestion();
                
                String userAnswer = InputHelper.getMultipleChoiceAnswer("Your answer: ");
                userAnswers.add(userAnswer);
                
                // Check if answer is correct (get full question with answer)
                Question fullQuestion = questionDAO.findQuestionById(question.getQuestionId());
                if (fullQuestion != null && fullQuestion.isCorrectAnswer(userAnswer)) {
                    correctCount++;
                    totalScore += fullQuestion.getPoints();
                }
                
                // Show progress
                System.out.println("Progress: " + (i + 1) + "/" + questions.size() + " questions completed");
                
                if (i < questions.size() - 1) {
                    InputHelper.waitForEnter("Press Enter for next question...");
                    InputHelper.clearScreen();
                    InputHelper.displayHeader("Quiz in Progress");
                }
            }
            
            // Complete the quiz
            result.setCorrectAnswers(correctCount);
            result.setWrongAnswers(questions.size() - correctCount);
            result.setScore(totalScore);
            result.completeQuiz();
            
            // Save result to database
            int resultId = resultDAO.createResult(result);
            
            if (resultId > 0) {
                result.setResultId(resultId);
                
                // Display immediate results
                displayQuizResults(result, quiz, questions, userAnswers);
                
                return result;
            } else {
                InputHelper.displayError("Failed to save quiz results.");
                return null;
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while taking the quiz: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Display quiz results with detailed breakdown
     * @param result Result object
     * @param quiz Quiz object
     * @param questions List of questions
     * @param userAnswers List of user answers
     */
    private void displayQuizResults(Result result, Quiz quiz, List<Question> questions, List<String> userAnswers) {
        InputHelper.clearScreen();
        InputHelper.displayHeader("Quiz Results");
        
        // Display basic results
        result.displayResult();
        
        // Ask if user wants to see detailed review
        boolean showReview = InputHelper.getConfirmation("Would you like to review your answers?");
        
        if (showReview) {
            InputHelper.displayHeader("Answer Review");
            
            // Get questions with correct answers
            List<Question> fullQuestions = questionDAO.getQuestionsByQuizId(quiz.getQuizId());
            
            for (int i = 0; i < questions.size() && i < userAnswers.size() && i < fullQuestions.size(); i++) {
                Question question = fullQuestions.get(i);
                String userAnswer = userAnswers.get(i);
                boolean isCorrect = question.isCorrectAnswer(userAnswer);
                
                InputHelper.displaySeparator();
                System.out.println("Question " + (i + 1) + ": " + question.getQuestionText());
                System.out.println("Your Answer: " + userAnswer + " - " + question.getOptionText(userAnswer));
                System.out.println("Correct Answer: " + question.getCorrectAnswer() + " - " + question.getOptionText(question.getCorrectAnswer()));
                System.out.println("Result: " + (isCorrect ? "✅ Correct" : "❌ Wrong"));
                
                if (!question.getExplanation().isEmpty()) {
                    System.out.println("Explanation: " + question.getExplanation());
                }
                
                System.out.println("Points: " + (isCorrect ? question.getPoints() : 0) + "/" + question.getPoints());
                
                if (i < questions.size() - 1) {
                    InputHelper.waitForEnter("Press Enter for next question...");
                }
            }
        }
    }
    
    /**
     * Display user's quiz history
     * @param currentUser Current user
     */
    public void displayUserResults(User currentUser) {
        if (currentUser == null) {
            InputHelper.displayError("You must be logged in to view results.");
            return;
        }
        
        InputHelper.displayHeader("My Quiz Results");
        
        try {
            List<Result> results = resultDAO.getResultsByUserId(currentUser.getUserId());
            
            if (results.isEmpty()) {
                InputHelper.displayInfo("You haven't taken any quizzes yet.");
                return;
            }
            
            System.out.printf("%-5s %-8s %-10s %-10s %-12s %-10s%n", 
                "ID", "Quiz ID", "Score", "Questions", "Percentage", "Status");
            InputHelper.displaySeparator();
            
            for (Result result : results) {
                System.out.printf("%-5d %-8d %-10d %-10d %-12.1f%% %-10s%n",
                    result.getResultId(),
                    result.getQuizId(),
                    result.getScore(),
                    result.getTotalQuestions(),
                    result.getPercentage(),
                    result.getStatus());
            }
            
            // Display statistics
            double[] stats = resultDAO.getUserStatistics(currentUser.getUserId());
            InputHelper.displaySeparator();
            System.out.println("Your Statistics:");
            System.out.println("Total Quizzes Completed: " + (int)stats[0]);
            System.out.println("Average Score: " + String.format("%.1f%%", stats[1]));
            System.out.println("Best Score: " + String.format("%.1f%%", stats[2]));
            System.out.println("Total Time Spent: " + formatTime((int)stats[3]));
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while retrieving results: " + e.getMessage());
        }
    }
    
    /**
     * Display detailed result by ID
     * @param resultId Result ID
     * @param currentUser Current user
     */
    public void displayResultDetails(int resultId, User currentUser) {
        if (currentUser == null) {
            InputHelper.displayError("You must be logged in to view result details.");
            return;
        }
        
        try {
            Result result = resultDAO.findResultById(resultId);
            
            if (result == null) {
                InputHelper.displayError("Result not found.");
                return;
            }
            
            // Check if result belongs to current user
            if (result.getUserId() != currentUser.getUserId()) {
                InputHelper.displayError("You can only view your own results.");
                return;
            }
            
            // Get quiz information
            Quiz quiz = quizDAO.findQuizById(result.getQuizId());
            
            InputHelper.displayHeader("Result Details");
            
            if (quiz != null) {
                System.out.println("Quiz: " + quiz.getTitle());
                System.out.println("Description: " + quiz.getDescription());
                System.out.println("Difficulty: " + quiz.getDifficulty());
            }
            
            result.displayResult();
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while retrieving result details: " + e.getMessage());
        }
    }
    
    /**
     * Display quiz leaderboard
     * @param quizId Quiz ID
     */
    public void displayQuizLeaderboard(int quizId) {
        InputHelper.displayHeader("Quiz Leaderboard");
        
        try {
            Quiz quiz = quizDAO.findQuizById(quizId);
            if (quiz == null) {
                InputHelper.displayError("Quiz not found.");
                return;
            }
            
            System.out.println("Quiz: " + quiz.getTitle());
            InputHelper.displaySeparator();
            
            List<Result> results = resultDAO.getResultsByQuizId(quizId);
            
            if (results.isEmpty()) {
                InputHelper.displayInfo("No one has taken this quiz yet.");
                return;
            }
            
            System.out.printf("%-5s %-20s %-10s %-12s %-10s%n", 
                "Rank", "User", "Score", "Percentage", "Time");
            InputHelper.displaySeparator();
            
            for (int i = 0; i < Math.min(10, results.size()); i++) {
                Result result = results.get(i);
                String timeStr = formatTime(result.getTimeTaken());
                
                System.out.printf("%-5d %-20s %-10d %-12.1f%% %-10s%n",
                    (i + 1),
                    "User " + result.getUserId(), // In real app, would show username
                    result.getScore(),
                    result.getPercentage(),
                    timeStr);
            }
            
            // Display quiz statistics
            double[] stats = resultDAO.getQuizStatistics(quizId);
            InputHelper.displaySeparator();
            System.out.println("Quiz Statistics:");
            System.out.println("Total Attempts: " + (int)stats[0]);
            System.out.println("Average Score: " + String.format("%.1f%%", stats[1]));
            System.out.println("Highest Score: " + String.format("%.1f%%", stats[2]));
            System.out.println("Lowest Score: " + String.format("%.1f%%", stats[3]));
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while retrieving leaderboard: " + e.getMessage());
        }
    }
    
    /**
     * Get user's best result for a quiz
     * @param userId User ID
     * @param quizId Quiz ID
     * @return Best result, or null if not found
     */
    public Result getUserBestResult(int userId, int quizId) {
        try {
            return resultDAO.getBestResult(userId, quizId);
        } catch (Exception e) {
            InputHelper.displayError("Error retrieving best result: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Check if user has already taken a quiz
     * @param userId User ID
     * @param quizId Quiz ID
     * @return true if user has taken the quiz, false otherwise
     */
    public boolean hasUserTakenQuiz(int userId, int quizId) {
        try {
            return resultDAO.hasUserTakenQuiz(userId, quizId);
        } catch (Exception e) {
            InputHelper.displayError("Error checking quiz history: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Format time in seconds to readable format
     * @param seconds Time in seconds
     * @return Formatted time string
     */
    private String formatTime(int seconds) {
        if (seconds < 60) {
            return seconds + "s";
        } else if (seconds < 3600) {
            int minutes = seconds / 60;
            int remainingSeconds = seconds % 60;
            return minutes + "m " + remainingSeconds + "s";
        } else {
            int hours = seconds / 3600;
            int minutes = (seconds % 3600) / 60;
            return hours + "h " + minutes + "m";
        }
    }
    
    /**
     * Delete a result (admin function)
     * @param resultId Result ID
     * @param currentUser Current user
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteResult(int resultId, User currentUser) {
        if (currentUser == null) {
            InputHelper.displayError("You must be logged in to delete results.");
            return false;
        }
        
        try {
            Result result = resultDAO.findResultById(resultId);
            
            if (result == null) {
                InputHelper.displayError("Result not found.");
                return false;
            }
            
            // Check if result belongs to current user
            if (result.getUserId() != currentUser.getUserId()) {
                InputHelper.displayError("You can only delete your own results.");
                return false;
            }
            
            boolean confirm = InputHelper.getConfirmation("Are you sure you want to delete this result?");
            
            if (confirm) {
                boolean success = resultDAO.deleteResult(resultId);
                if (success) {
                    InputHelper.displaySuccess("Result deleted successfully.");
                    return true;
                } else {
                    InputHelper.displayError("Failed to delete result.");
                    return false;
                }
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while deleting result: " + e.getMessage());
        }
        
        return false;
    }
}
