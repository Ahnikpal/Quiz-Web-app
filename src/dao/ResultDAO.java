package dao;

import models.Result;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ResultDAO class handles all database operations related to Result entity
 * Implements CRUD operations with proper exception handling
 */
public class ResultDAO {
    
    private Connection connection;
    
    public ResultDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Create a new result in the database
     * @param result Result object to be created
     * @return Generated result ID, or -1 if creation failed
     */
    public int createResult(Result result) {
        String sql = "INSERT INTO results (user_id, quiz_id, score, total_questions, correct_answers, wrong_answers, percentage, start_time, end_time, time_taken, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, result.getUserId());
            stmt.setInt(2, result.getQuizId());
            stmt.setInt(3, result.getScore());
            stmt.setInt(4, result.getTotalQuestions());
            stmt.setInt(5, result.getCorrectAnswers());
            stmt.setInt(6, result.getWrongAnswers());
            stmt.setDouble(7, result.getPercentage());
            stmt.setTimestamp(8, result.getStartTime() != null ? Timestamp.valueOf(result.getStartTime()) : null);
            stmt.setTimestamp(9, result.getEndTime() != null ? Timestamp.valueOf(result.getEndTime()) : null);
            stmt.setInt(10, result.getTimeTaken());
            stmt.setString(11, result.getStatus());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int resultId = generatedKeys.getInt(1);
                    result.setResultId(resultId);
                    System.out.println("✅ Result saved successfully with ID: " + resultId);
                    return resultId;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating result: " + e.getMessage());
        }
        
        return -1;
    }
    
    /**
     * Find result by ID
     * @param resultId Result ID
     * @return Result object if found, null otherwise
     */
    public Result findResultById(int resultId) {
        String sql = "SELECT * FROM results WHERE result_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, resultId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToResult(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error finding result by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all results for a specific user
     * @param userId User ID
     * @return List of results for the user
     */
    public List<Result> getResultsByUserId(int userId) {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT r.*, q.title as quiz_title FROM results r " +
                    "JOIN quizzes q ON r.quiz_id = q.quiz_id " +
                    "WHERE r.user_id = ? ORDER BY r.start_time DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToResult(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting results by user ID: " + e.getMessage());
        }
        
        return results;
    }
    
    /**
     * Get all results for a specific quiz
     * @param quizId Quiz ID
     * @return List of results for the quiz
     */
    public List<Result> getResultsByQuizId(int quizId) {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT r.*, u.username, u.full_name FROM results r " +
                    "JOIN users u ON r.user_id = u.user_id " +
                    "WHERE r.quiz_id = ? ORDER BY r.percentage DESC, r.start_time DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToResult(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting results by quiz ID: " + e.getMessage());
        }
        
        return results;
    }
    
    /**
     * Update result information
     * @param result Result object with updated information
     * @return true if update successful, false otherwise
     */
    public boolean updateResult(Result result) {
        String sql = "UPDATE results SET score = ?, correct_answers = ?, wrong_answers = ?, percentage = ?, end_time = ?, time_taken = ?, status = ? WHERE result_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, result.getScore());
            stmt.setInt(2, result.getCorrectAnswers());
            stmt.setInt(3, result.getWrongAnswers());
            stmt.setDouble(4, result.getPercentage());
            stmt.setTimestamp(5, result.getEndTime() != null ? Timestamp.valueOf(result.getEndTime()) : null);
            stmt.setInt(6, result.getTimeTaken());
            stmt.setString(7, result.getStatus());
            stmt.setInt(8, result.getResultId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Result updated successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating result: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Delete result by ID
     * @param resultId Result ID
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteResult(int resultId) {
        String sql = "DELETE FROM results WHERE result_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, resultId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Result deleted successfully");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting result: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get user's best result for a specific quiz
     * @param userId User ID
     * @param quizId Quiz ID
     * @return Best result for the user in the quiz
     */
    public Result getBestResult(int userId, int quizId) {
        String sql = "SELECT * FROM results WHERE user_id = ? AND quiz_id = ? ORDER BY percentage DESC, score DESC LIMIT 1";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToResult(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting best result: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get user's latest result for a specific quiz
     * @param userId User ID
     * @param quizId Quiz ID
     * @return Latest result for the user in the quiz
     */
    public Result getLatestResult(int userId, int quizId) {
        String sql = "SELECT * FROM results WHERE user_id = ? AND quiz_id = ? ORDER BY start_time DESC LIMIT 1";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToResult(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting latest result: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get quiz statistics
     * @param quizId Quiz ID
     * @return Array with [totalAttempts, averageScore, highestScore, lowestScore]
     */
    public double[] getQuizStatistics(int quizId) {
        String sql = "SELECT COUNT(*) as total_attempts, AVG(percentage) as avg_score, MAX(percentage) as max_score, MIN(percentage) as min_score FROM results WHERE quiz_id = ? AND status = 'COMPLETED'";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new double[] {
                    rs.getDouble("total_attempts"),
                    rs.getDouble("avg_score"),
                    rs.getDouble("max_score"),
                    rs.getDouble("min_score")
                };
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting quiz statistics: " + e.getMessage());
        }
        
        return new double[] {0, 0, 0, 0};
    }
    
    /**
     * Get user statistics
     * @param userId User ID
     * @return Array with [totalQuizzes, averageScore, bestScore, totalTime]
     */
    public double[] getUserStatistics(int userId) {
        String sql = "SELECT COUNT(*) as total_quizzes, AVG(percentage) as avg_score, MAX(percentage) as best_score, SUM(time_taken) as total_time FROM results WHERE user_id = ? AND status = 'COMPLETED'";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new double[] {
                    rs.getDouble("total_quizzes"),
                    rs.getDouble("avg_score"),
                    rs.getDouble("best_score"),
                    rs.getDouble("total_time")
                };
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting user statistics: " + e.getMessage());
        }
        
        return new double[] {0, 0, 0, 0};
    }
    
    /**
     * Check if user has already taken a quiz
     * @param userId User ID
     * @param quizId Quiz ID
     * @return true if user has taken the quiz, false otherwise
     */
    public boolean hasUserTakenQuiz(int userId, int quizId) {
        String sql = "SELECT COUNT(*) FROM results WHERE user_id = ? AND quiz_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, quizId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error checking if user has taken quiz: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to Result object
     * @param rs ResultSet from database query
     * @return Result object
     * @throws SQLException if mapping fails
     */
    private Result mapResultSetToResult(ResultSet rs) throws SQLException {
        Result result = new Result();
        result.setResultId(rs.getInt("result_id"));
        result.setUserId(rs.getInt("user_id"));
        result.setQuizId(rs.getInt("quiz_id"));
        result.setScore(rs.getInt("score"));
        result.setTotalQuestions(rs.getInt("total_questions"));
        result.setCorrectAnswers(rs.getInt("correct_answers"));
        result.setWrongAnswers(rs.getInt("wrong_answers"));
        result.setPercentage(rs.getDouble("percentage"));
        result.setTimeTaken(rs.getInt("time_taken"));
        result.setStatus(rs.getString("status"));
        
        Timestamp startTime = rs.getTimestamp("start_time");
        if (startTime != null) {
            result.setStartTime(startTime.toLocalDateTime());
        }
        
        Timestamp endTime = rs.getTimestamp("end_time");
        if (endTime != null) {
            result.setEndTime(endTime.toLocalDateTime());
        }
        
        return result;
    }
}
