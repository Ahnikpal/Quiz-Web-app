package dao;

import models.Question;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * QuestionDAO class handles all database operations related to Question entity
 * Implements CRUD operations with proper exception handling
 */
public class QuestionDAO {
    
    private Connection connection;
    
    public QuestionDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new question in the database
     * @param question Question object to be created
     * @return Generated question ID, or -1 if creation failed
     */
    public int createQuestion(Question question) {
        String sql = "INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_answer, explanation, points) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, question.getQuizId());
            stmt.setString(2, question.getQuestionText());
            stmt.setString(3, question.getOptionA());
            stmt.setString(4, question.getOptionB());
            stmt.setString(5, question.getOptionC());
            stmt.setString(6, question.getOptionD());
            stmt.setString(7, question.getCorrectAnswer());
            stmt.setString(8, question.getExplanation());
            stmt.setInt(9, question.getPoints());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int questionId = generatedKeys.getInt(1);
                    question.setQuestionId(questionId);
                    System.out.println("✅ Question created successfully with ID: " + questionId);
                    return questionId;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating question: " + e.getMessage());
        }
        
        return -1;
    }
    
    /**
     * Find question by ID
     * @param questionId Question ID
     * @return Question object if found, null otherwise
     */
    public Question findQuestionById(int questionId) {
        String sql = "SELECT * FROM questions WHERE question_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, questionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToQuestion(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error finding question by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all questions for a specific quiz
     * @param quizId Quiz ID
     * @return List of questions for the quiz
     */
    public List<Question> getQuestionsByQuizId(int quizId) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE quiz_id = ? ORDER BY question_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                questions.add(mapResultSetToQuestion(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting questions by quiz ID: " + e.getMessage());
        }
        
        return questions;
    }
    
    /**
     * Get questions for quiz taking (without correct answers and explanations)
     * @param quizId Quiz ID
     * @return List of questions for taking the quiz
     */
    public List<Question> getQuestionsForQuiz(int quizId) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT question_id, quiz_id, question_text, option_a, option_b, option_c, option_d, points FROM questions WHERE quiz_id = ? ORDER BY question_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Question question = new Question();
                question.setQuestionId(rs.getInt("question_id"));
                question.setQuizId(rs.getInt("quiz_id"));
                question.setQuestionText(rs.getString("question_text"));
                question.setOptionA(rs.getString("option_a"));
                question.setOptionB(rs.getString("option_b"));
                question.setOptionC(rs.getString("option_c"));
                question.setOptionD(rs.getString("option_d"));
                question.setPoints(rs.getInt("points"));
                // Don't include correct answer and explanation for quiz taking
                questions.add(question);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting questions for quiz: " + e.getMessage());
        }
        
        return questions;
    }
    
    /**
     * Update question information
     * @param question Question object with updated information
     * @return true if update successful, false otherwise
     */
    public boolean updateQuestion(Question question) {
        String sql = "UPDATE questions SET question_text = ?, option_a = ?, option_b = ?, option_c = ?, option_d = ?, correct_answer = ?, explanation = ?, points = ? WHERE question_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, question.getQuestionText());
            stmt.setString(2, question.getOptionA());
            stmt.setString(3, question.getOptionB());
            stmt.setString(4, question.getOptionC());
            stmt.setString(5, question.getOptionD());
            stmt.setString(6, question.getCorrectAnswer());
            stmt.setString(7, question.getExplanation());
            stmt.setInt(8, question.getPoints());
            stmt.setInt(9, question.getQuestionId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Question updated successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating question: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Delete question by ID
     * @param questionId Question ID
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteQuestion(int questionId) {
        String sql = "DELETE FROM questions WHERE question_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, questionId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Question deleted successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting question: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Delete all questions for a specific quiz
     * @param quizId Quiz ID
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteQuestionsByQuizId(int quizId) {
        String sql = "DELETE FROM questions WHERE quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            int rowsAffected = stmt.executeUpdate();
            
            System.out.println("✅ " + rowsAffected + " questions deleted for quiz ID: " + quizId);
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting questions by quiz ID: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get question count for a specific quiz
     * @param quizId Quiz ID
     * @return Number of questions in the quiz
     */
    public int getQuestionCount(int quizId) {
        String sql = "SELECT COUNT(*) FROM questions WHERE quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting question count: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Get total points for a quiz
     * @param quizId Quiz ID
     * @return Total points available in the quiz
     */
    public int getTotalPoints(int quizId) {
        String sql = "SELECT SUM(points) FROM questions WHERE quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting total points: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Check if a question belongs to a specific quiz
     * @param questionId Question ID
     * @param quizId Quiz ID
     * @return true if question belongs to quiz, false otherwise
     */
    public boolean questionBelongsToQuiz(int questionId, int quizId) {
        String sql = "SELECT COUNT(*) FROM questions WHERE question_id = ? AND quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, questionId);
            stmt.setInt(2, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error checking question ownership: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to Question object
     * @param rs ResultSet from database query
     * @return Question object
     * @throws SQLException if mapping fails
     */
    private Question mapResultSetToQuestion(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setQuestionId(rs.getInt("question_id"));
        question.setQuizId(rs.getInt("quiz_id"));
        question.setQuestionText(rs.getString("question_text"));
        question.setOptionA(rs.getString("option_a"));
        question.setOptionB(rs.getString("option_b"));
        question.setOptionC(rs.getString("option_c"));
        question.setOptionD(rs.getString("option_d"));
        question.setCorrectAnswer(rs.getString("correct_answer"));
        question.setExplanation(rs.getString("explanation"));
        question.setPoints(rs.getInt("points"));
        
        return question;
    }
}
