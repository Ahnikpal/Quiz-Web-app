-- Complete Database Setup for Screenshot Detection
DROP DATABASE IF EXISTS quizdb;
CREATE DATABASE quizdb;
USE quizdb;

-- Create users table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    INDEX idx_username (username),
    INDEX idx_email (email)
);

-- Create quizzes table
CREATE TABLE quizzes (
    quiz_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    time_limit INT DEFAULT 0,
    total_questions INT DEFAULT 0,
    difficulty ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'MEDIUM',
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_created_by (created_by),
    INDEX idx_is_active (is_active),
    INDEX idx_difficulty (difficulty)
);

-- Create questions table
CREATE TABLE questions (
    question_id INT AUTO_INCREMENT PRIMARY KEY,
    quiz_id INT NOT NULL,
    question_text TEXT NOT NULL,
    option_a VARCHAR(500) NOT NULL,
    option_b VARCHAR(500) NOT NULL,
    option_c VARCHAR(500) NOT NULL,
    option_d VARCHAR(500) NOT NULL,
    correct_answer ENUM('A', 'B', 'C', 'D') NOT NULL,
    explanation TEXT,
    points INT DEFAULT 1,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE CASCADE,
    INDEX idx_quiz_id (quiz_id)
);

-- Create results table
CREATE TABLE results (
    result_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    quiz_id INT NOT NULL,
    score INT DEFAULT 0,
    total_questions INT NOT NULL,
    correct_answers INT DEFAULT 0,
    wrong_answers INT DEFAULT 0,
    percentage DECIMAL(5,2) DEFAULT 0.00,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    time_taken INT DEFAULT 0,
    status ENUM('COMPLETED', 'INCOMPLETE', 'TIMEOUT') DEFAULT 'INCOMPLETE',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_quiz_id (quiz_id),
    INDEX idx_percentage (percentage),
    INDEX idx_status (status)
);

-- Create attendance table
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    quiz_id INT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'LATE') DEFAULT 'PRESENT',
    marked_by INT NOT NULL,
    marked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE SET NULL,
    FOREIGN KEY (marked_by) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_date (user_id, attendance_date),
    INDEX idx_attendance_date (attendance_date),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
);

-- Create screenshot_logs table (CRITICAL FOR SCREENSHOT DETECTION)
CREATE TABLE screenshot_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    full_name VARCHAR(255),
    timestamp DATETIME NOT NULL,
    page VARCHAR(100),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_timestamp (timestamp),
    INDEX idx_created_at (created_at)
);

-- Insert sample users
INSERT INTO users (username, email, password, full_name) VALUES
('admin', 'admin@quiz.com', 'admin123', 'System Administrator'),
('john_doe', 'john@example.com', 'password123', 'John Doe'),
('jane_smith', 'jane@example.com', 'password123', 'Jane Smith'),
('student1', 'student1@example.com', 'student123', 'Alice Johnson'),
('teacher1', 'teacher1@example.com', 'teacher123', 'Bob Wilson');

-- Insert sample quiz
INSERT INTO quizzes (title, description, created_by, time_limit, difficulty) VALUES
('Java Basics', 'Test your knowledge of Java programming fundamentals', 1, 30, 'EASY');

-- Insert sample questions
INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_answer, explanation, points) VALUES
(1, 'What is the correct way to declare a variable in Java?', 'var x = 10;', 'int x = 10;', 'x = 10;', 'declare int x = 10;', 'B', 'In Java, you must specify the data type when declaring a variable.', 5),
(1, 'Which of the following is NOT a primitive data type in Java?', 'int', 'String', 'boolean', 'char', 'B', 'String is a class, not a primitive data type in Java.', 5);

-- Update quiz question counts
UPDATE quizzes SET total_questions = (SELECT COUNT(*) FROM questions WHERE questions.quiz_id = quizzes.quiz_id);

-- Create attendance view
CREATE OR REPLACE VIEW attendance_view AS
SELECT 
    a.attendance_id,
    u.username AS student_name,
    u.full_name AS student_full_name,
    q.title AS quiz_title,
    a.attendance_date,
    a.status,
    m.username AS marked_by_teacher,
    a.marked_at,
    a.notes
FROM attendance a
JOIN users u ON a.user_id = u.user_id
LEFT JOIN quizzes q ON a.quiz_id = q.quiz_id
JOIN users m ON a.marked_by = m.user_id
ORDER BY a.attendance_date DESC, u.username;

-- Test screenshot logging (insert sample data)
INSERT INTO screenshot_logs (username, full_name, timestamp, page, user_agent) VALUES
('student1', 'Alice Johnson', NOW(), 'quiz-attempt', 'Mozilla/5.0 Test Browser'),
('john_doe', 'John Doe', NOW(), 'quiz-list', 'Mozilla/5.0 Test Browser');

SELECT 'Database setup completed successfully!' as Status;
SELECT CONCAT('Total Users: ', COUNT(*)) as Users FROM users;
SELECT CONCAT('Total Screenshot Logs: ', COUNT(*)) as ScreenshotLogs FROM screenshot_logs;
