package dao;

import models.Quiz;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * QuizDAO class handles all database operations related to Quiz entity
 * Implements CRUD operations with proper exception handling
 */
public class QuizDAO {
    
    private Connection connection;
    
    public QuizDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new quiz in the database
     * @param quiz Quiz object to be created
     * @return Generated quiz ID, or -1 if creation failed
     */
    public int createQuiz(Quiz quiz) {
        String sql = "INSERT INTO quizzes (title, description, created_by, time_limit, difficulty, created_at, updated_at, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            stmt.setInt(3, quiz.getCreatedBy());
            stmt.setInt(4, quiz.getTimeLimit());
            stmt.setString(5, quiz.getDifficulty());
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setBoolean(8, quiz.isActive());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int quizId = generatedKeys.getInt(1);
                    quiz.setQuizId(quizId);
                    System.out.println("✅ Quiz created successfully with ID: " + quizId);
                    return quizId;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating quiz: " + e.getMessage());
        }
        
        return -1;
    }
    
    /**
     * Find quiz by ID
     * @param quizId Quiz ID
     * @return Quiz object if found, null otherwise
     */
    public Quiz findQuizById(int quizId) {
        String sql = "SELECT q.*, COUNT(qu.question_id) as total_questions FROM quizzes q " +
                    "LEFT JOIN questions qu ON q.quiz_id = qu.quiz_id " +
                    "WHERE q.quiz_id = ? GROUP BY q.quiz_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToQuiz(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error finding quiz by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all active quizzes
     * @return List of active quizzes
     */
    public List<Quiz> getAllActiveQuizzes() {
        List<Quiz> quizzes = new ArrayList<>();
        String sql = "SELECT q.*, COUNT(qu.question_id) as total_questions FROM quizzes q " +
                    "LEFT JOIN questions qu ON q.quiz_id = qu.quiz_id " +
                    "WHERE q.is_active = true GROUP BY q.quiz_id ORDER BY q.created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                quizzes.add(mapResultSetToQuiz(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting active quizzes: " + e.getMessage());
        }
        
        return quizzes;
    }
    
    /**
     * Get quizzes created by a specific user
     * @param userId User ID
     * @return List of quizzes created by the user
     */
    public List<Quiz> getQuizzesByUser(int userId) {
        List<Quiz> quizzes = new ArrayList<>();
        String sql = "SELECT q.*, COUNT(qu.question_id) as total_questions FROM quizzes q " +
                    "LEFT JOIN questions qu ON q.quiz_id = qu.quiz_id " +
                    "WHERE q.created_by = ? GROUP BY q.quiz_id ORDER BY q.created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                quizzes.add(mapResultSetToQuiz(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting quizzes by user: " + e.getMessage());
        }
        
        return quizzes;
    }
    
    /**
     * Update quiz information
     * @param quiz Quiz object with updated information
     * @return true if update successful, false otherwise
     */
    public boolean updateQuiz(Quiz quiz) {
        String sql = "UPDATE quizzes SET title = ?, description = ?, time_limit = ?, difficulty = ?, updated_at = ? WHERE quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            stmt.setInt(3, quiz.getTimeLimit());
            stmt.setString(4, quiz.getDifficulty());
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(6, quiz.getQuizId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Quiz updated successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating quiz: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Delete quiz by ID (soft delete - set inactive)
     * @param quizId Quiz ID
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteQuiz(int quizId) {
        String sql = "UPDATE quizzes SET is_active = false, updated_at = ? WHERE quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, quizId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Quiz deleted successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting quiz: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Update total questions count for a quiz
     * @param quizId Quiz ID
     * @return true if update successful, false otherwise
     */
    public boolean updateQuestionCount(int quizId) {
        String sql = "UPDATE quizzes SET total_questions = (SELECT COUNT(*) FROM questions WHERE quiz_id = ?) WHERE quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            stmt.setInt(2, quizId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating question count: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Search quizzes by title or description
     * @param searchTerm Search term
     * @return List of matching quizzes
     */
    public List<Quiz> searchQuizzes(String searchTerm) {
        List<Quiz> quizzes = new ArrayList<>();
        String sql = "SELECT q.*, COUNT(qu.question_id) as total_questions FROM quizzes q " +
                    "LEFT JOIN questions qu ON q.quiz_id = qu.quiz_id " +
                    "WHERE q.is_active = true AND (q.title LIKE ? OR q.description LIKE ?) " +
                    "GROUP BY q.quiz_id ORDER BY q.created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                quizzes.add(mapResultSetToQuiz(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error searching quizzes: " + e.getMessage());
        }
        
        return quizzes;
    }
    
    /**
     * Map ResultSet to Quiz object
     * @param rs ResultSet from database query
     * @return Quiz object
     * @throws SQLException if mapping fails
     */
    private Quiz mapResultSetToQuiz(ResultSet rs) throws SQLException {
        Quiz quiz = new Quiz();
        quiz.setQuizId(rs.getInt("quiz_id"));
        quiz.setTitle(rs.getString("title"));
        quiz.setDescription(rs.getString("description"));
        quiz.setCreatedBy(rs.getInt("created_by"));
        quiz.setTimeLimit(rs.getInt("time_limit"));
        quiz.setDifficulty(rs.getString("difficulty"));
        quiz.setActive(rs.getBoolean("is_active"));
        quiz.setTotalQuestions(rs.getInt("total_questions"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            quiz.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            quiz.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return quiz;
    }
}
