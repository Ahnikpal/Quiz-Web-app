package services;

import dao.QuizDAO;
import dao.QuestionDAO;
import models.Quiz;
import models.Question;
import models.User;
import utils.InputHelper;
import java.sql.Connection;
import java.util.List;

/**
 * QuizService class handles business logic for Quiz operations
 * Acts as an intermediary between the UI and DAO layers
 */
public class QuizService {
    
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    
    public QuizService(Connection connection) {
        this.quizDAO = new QuizDAO(connection);
        this.questionDAO = new QuestionDAO(connection);
    }
    
    /**
     * Create a new quiz
     * @param currentUser Current logged-in user
     * @return Created quiz object, or null if creation failed
     */
    public Quiz createQuiz(User currentUser) {
        if (currentUser == null) {
            InputHelper.displayError("You must be logged in to create a quiz.");
            return null;
        }
        
        InputHelper.displayHeader("Create New Quiz");
        
        try {
            // Get quiz information
            String title = InputHelper.getNonEmptyString("Enter quiz title: ");
            String description = InputHelper.getNonEmptyString("Enter quiz description: ");
            String difficulty = InputHelper.getDifficulty("Enter difficulty level");
            int timeLimit = InputHelper.getIntInRange("Enter time limit in minutes (0 for no limit): ", 0, 300);
            
            // Create quiz object
            Quiz quiz = new Quiz(title, description, currentUser.getUserId(), timeLimit, difficulty);
            
            // Save quiz to database
            int quizId = quizDAO.createQuiz(quiz);
            
            if (quizId > 0) {
                InputHelper.displaySuccess("Quiz created successfully!");
                InputHelper.displayInfo("Quiz ID: " + quizId);
                
                // Ask if user wants to add questions now
                boolean addQuestions = InputHelper.getConfirmation("Would you like to add questions now?");
                if (addQuestions) {
                    addQuestionsToQuiz(quiz);
                }
                
                return quiz;
            } else {
                InputHelper.displayError("Failed to create quiz. Please try again.");
                return null;
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while creating quiz: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Add questions to a quiz
     * @param quiz Quiz to add questions to
     */
    public void addQuestionsToQuiz(Quiz quiz) {
        if (quiz == null) {
            InputHelper.displayError("Invalid quiz.");
            return;
        }
        
        InputHelper.displayHeader("Add Questions to Quiz: " + quiz.getTitle());
        
        boolean addMore = true;
        int questionCount = 0;
        
        while (addMore) {
            try {
                InputHelper.displaySeparator();
                System.out.println("Question #" + (questionCount + 1));
                
                String questionText = InputHelper.getNonEmptyString("Enter question: ");
                String optionA = InputHelper.getNonEmptyString("Enter option A: ");
                String optionB = InputHelper.getNonEmptyString("Enter option B: ");
                String optionC = InputHelper.getNonEmptyString("Enter option C: ");
                String optionD = InputHelper.getNonEmptyString("Enter option D: ");
                String correctAnswer = InputHelper.getMultipleChoiceAnswer("Enter correct answer (A/B/C/D): ");
                String explanation = InputHelper.getString("Enter explanation (optional): ");
                int points = InputHelper.getIntInRange("Enter points for this question: ", 1, 100);
                
                // Create question object
                Question question = new Question(quiz.getQuizId(), questionText, optionA, optionB, 
                                               optionC, optionD, correctAnswer, explanation, points);
                
                // Save question to database
                int questionId = questionDAO.createQuestion(question);
                
                if (questionId > 0) {
                    questionCount++;
                    InputHelper.displaySuccess("Question added successfully!");
                    
                    // Update quiz question count
                    quizDAO.updateQuestionCount(quiz.getQuizId());
                    
                    addMore = InputHelper.getConfirmation("Add another question?");
                } else {
                    InputHelper.displayError("Failed to add question. Please try again.");
                    addMore = InputHelper.getConfirmation("Try adding this question again?");
                }
                
            } catch (Exception e) {
                InputHelper.displayError("An error occurred while adding question: " + e.getMessage());
                addMore = InputHelper.getConfirmation("Continue adding questions?");
            }
        }
        
        InputHelper.displaySuccess("Total questions added: " + questionCount);
    }
    
    /**
     * Display all available quizzes
     */
    public void displayAllQuizzes() {
        InputHelper.displayHeader("Available Quizzes");
        
        try {
            List<Quiz> quizzes = quizDAO.getAllActiveQuizzes();
            
            if (quizzes.isEmpty()) {
                InputHelper.displayInfo("No quizzes available at the moment.");
                return;
            }
            
            System.out.printf("%-5s %-30s %-15s %-10s %-10s%n", "ID", "Title", "Difficulty", "Questions", "Time Limit");
            InputHelper.displaySeparator();
            
            for (Quiz quiz : quizzes) {
                String timeLimit = quiz.getTimeLimit() > 0 ? quiz.getTimeLimit() + " min" : "No limit";
                System.out.printf("%-5d %-30s %-15s %-10d %-10s%n", 
                    quiz.getQuizId(), 
                    quiz.getTitle().length() > 30 ? quiz.getTitle().substring(0, 27) + "..." : quiz.getTitle(),
                    quiz.getDifficulty(),
                    quiz.getTotalQuestions(),
                    timeLimit);
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while retrieving quizzes: " + e.getMessage());
        }
    }
    
    /**
     * Display quiz details
     * @param quizId Quiz ID
     */
    public void displayQuizDetails(int quizId) {
        try {
            Quiz quiz = quizDAO.findQuizById(quizId);
            
            if (quiz == null) {
                InputHelper.displayError("Quiz not found.");
                return;
            }
            
            quiz.displayQuizInfo();
            
            // Display questions if any
            List<Question> questions = questionDAO.getQuestionsByQuizId(quizId);
            if (!questions.isEmpty()) {
                InputHelper.displaySeparator();
                System.out.println("Questions Preview:");
                for (int i = 0; i < Math.min(3, questions.size()); i++) {
                    System.out.println((i + 1) + ". " + questions.get(i).getQuestionText());
                }
                if (questions.size() > 3) {
                    System.out.println("... and " + (questions.size() - 3) + " more questions");
                }
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while retrieving quiz details: " + e.getMessage());
        }
    }
    
    /**
     * Search quizzes by title or description
     */
    public void searchQuizzes() {
        InputHelper.displayHeader("Search Quizzes");
        
        try {
            String searchTerm = InputHelper.getNonEmptyString("Enter search term: ");
            List<Quiz> quizzes = quizDAO.searchQuizzes(searchTerm);
            
            if (quizzes.isEmpty()) {
                InputHelper.displayInfo("No quizzes found matching '" + searchTerm + "'.");
                return;
            }
            
            System.out.println("Found " + quizzes.size() + " quiz(es) matching '" + searchTerm + "':");
            InputHelper.displaySeparator();
            
            System.out.printf("%-5s %-30s %-15s %-10s%n", "ID", "Title", "Difficulty", "Questions");
            InputHelper.displaySeparator();
            
            for (Quiz quiz : quizzes) {
                System.out.printf("%-5d %-30s %-15s %-10d%n", 
                    quiz.getQuizId(), 
                    quiz.getTitle().length() > 30 ? quiz.getTitle().substring(0, 27) + "..." : quiz.getTitle(),
                    quiz.getDifficulty(),
                    quiz.getTotalQuestions());
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while searching quizzes: " + e.getMessage());
        }
    }
    
    /**
     * Get quiz by ID
     * @param quizId Quiz ID
     * @return Quiz object if found, null otherwise
     */
    public Quiz getQuizById(int quizId) {
        try {
            return quizDAO.findQuizById(quizId);
        } catch (Exception e) {
            InputHelper.displayError("Error retrieving quiz: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Get questions for a quiz (for taking the quiz)
     * @param quizId Quiz ID
     * @return List of questions
     */
    public List<Question> getQuestionsForQuiz(int quizId) {
        try {
            return questionDAO.getQuestionsForQuiz(quizId);
        } catch (Exception e) {
            InputHelper.displayError("Error retrieving questions: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Get questions with answers (for review)
     * @param quizId Quiz ID
     * @return List of questions with answers
     */
    public List<Question> getQuestionsWithAnswers(int quizId) {
        try {
            return questionDAO.getQuestionsByQuizId(quizId);
        } catch (Exception e) {
            InputHelper.displayError("Error retrieving questions with answers: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Delete a quiz (soft delete)
     * @param quizId Quiz ID
     * @param currentUser Current user
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteQuiz(int quizId, User currentUser) {
        if (currentUser == null) {
            InputHelper.displayError("You must be logged in to delete a quiz.");
            return false;
        }
        
        try {
            Quiz quiz = quizDAO.findQuizById(quizId);
            
            if (quiz == null) {
                InputHelper.displayError("Quiz not found.");
                return false;
            }
            
            // Check if user is the creator of the quiz
            if (quiz.getCreatedBy() != currentUser.getUserId()) {
                InputHelper.displayError("You can only delete quizzes that you created.");
                return false;
            }
            
            // Confirm deletion
            boolean confirm = InputHelper.getConfirmation("Are you sure you want to delete the quiz '" + quiz.getTitle() + "'?");
            
            if (confirm) {
                boolean success = quizDAO.deleteQuiz(quizId);
                if (success) {
                    InputHelper.displaySuccess("Quiz deleted successfully.");
                    return true;
                } else {
                    InputHelper.displayError("Failed to delete quiz.");
                    return false;
                }
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while deleting quiz: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Display quizzes created by current user
     * @param currentUser Current user
     */
    public void displayMyQuizzes(User currentUser) {
        if (currentUser == null) {
            InputHelper.displayError("You must be logged in to view your quizzes.");
            return;
        }
        
        InputHelper.displayHeader("My Quizzes");
        
        try {
            List<Quiz> quizzes = quizDAO.getQuizzesByUser(currentUser.getUserId());
            
            if (quizzes.isEmpty()) {
                InputHelper.displayInfo("You haven't created any quizzes yet.");
                return;
            }
            
            System.out.printf("%-5s %-30s %-15s %-10s %-10s%n", "ID", "Title", "Difficulty", "Questions", "Status");
            InputHelper.displaySeparator();
            
            for (Quiz quiz : quizzes) {
                String status = quiz.isActive() ? "Active" : "Inactive";
                System.out.printf("%-5d %-30s %-15s %-10d %-10s%n", 
                    quiz.getQuizId(), 
                    quiz.getTitle().length() > 30 ? quiz.getTitle().substring(0, 27) + "..." : quiz.getTitle(),
                    quiz.getDifficulty(),
                    quiz.getTotalQuestions(),
                    status);
            }
            
        } catch (Exception e) {
            InputHelper.displayError("An error occurred while retrieving your quizzes: " + e.getMessage());
        }
    }
    
    /**
     * Validate quiz for taking (has questions, is active)
     * @param quizId Quiz ID
     * @return true if quiz is valid for taking, false otherwise
     */
    public boolean isQuizValidForTaking(int quizId) {
        try {
            Quiz quiz = quizDAO.findQuizById(quizId);
            
            if (quiz == null) {
                InputHelper.displayError("Quiz not found.");
                return false;
            }
            
            if (!quiz.isActive()) {
                InputHelper.displayError("This quiz is not currently active.");
                return false;
            }
            
            if (quiz.getTotalQuestions() == 0) {
                InputHelper.displayError("This quiz has no questions yet.");
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            InputHelper.displayError("Error validating quiz: " + e.getMessage());
            return false;
        }
    }
}
