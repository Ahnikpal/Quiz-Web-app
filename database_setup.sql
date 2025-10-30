-- Quiz Management System Database Setup
-- Execute this script in MySQL to create the database and tables

-- Create database
CREATE DATABASE IF NOT EXISTS quizdb;
USE quizdb;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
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
CREATE TABLE IF NOT EXISTS quizzes (
    quiz_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    time_limit INT DEFAULT 0, -- Time limit in minutes, 0 = no limit
    total_questions INT DEFAULT 0,
    difficulty ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'MEDIUM',
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_created_by (created_by),
    INDEX idx_is_active (is_active),
    INDEX idx_difficulty (difficulty)
);

-- Create questions table
CREATE TABLE IF NOT EXISTS questions (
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
CREATE TABLE IF NOT EXISTS results (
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
    time_taken INT DEFAULT 0, -- Time taken in seconds
    status ENUM('COMPLETED', 'INCOMPLETE', 'TIMEOUT') DEFAULT 'INCOMPLETE',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_quiz_id (quiz_id),
    INDEX idx_percentage (percentage),
    INDEX idx_status (status)
);

-- Create attendance table
CREATE TABLE IF NOT EXISTS attendance (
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

-- Create screenshot_logs table
CREATE TABLE IF NOT EXISTS screenshot_logs (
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

-- Insert sample data for testing

-- Sample users
INSERT INTO users (username, email, password, full_name) VALUES
('admin', 'admin@quiz.com', 'admin123', 'System Administrator'),
('john_doe', 'john@example.com', 'password123', 'John Doe'),
('jane_smith', 'jane@example.com', 'password123', 'Jane Smith'),
('student1', 'student1@example.com', 'student123', 'Alice Johnson'),
('teacher1', 'teacher1@example.com', 'teacher123', 'Bob Wilson');

-- Sample quizzes
INSERT INTO quizzes (title, description, created_by, time_limit, difficulty) VALUES
('Java Basics', 'Test your knowledge of Java programming fundamentals', 1, 30, 'EASY'),
('Database Concepts', 'Questions about database design and SQL', 1, 45, 'MEDIUM'),
('Data Structures', 'Advanced data structures and algorithms', 1, 60, 'HARD'),
('Web Development', 'HTML, CSS, and JavaScript basics', 5, 25, 'EASY'),
('Object-Oriented Programming', 'OOP concepts and principles', 5, 40, 'MEDIUM');

-- Sample questions for Java Basics quiz (quiz_id = 1)
INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_answer, explanation, points) VALUES
(1, 'What is the correct way to declare a variable in Java?', 'var x = 10;', 'int x = 10;', 'x = 10;', 'declare int x = 10;', 'B', 'In Java, you must specify the data type when declaring a variable.', 5),
(1, 'Which of the following is NOT a primitive data type in Java?', 'int', 'String', 'boolean', 'char', 'B', 'String is a class, not a primitive data type in Java.', 5),
(1, 'What does JVM stand for?', 'Java Virtual Machine', 'Java Variable Method', 'Java Verified Module', 'Java Version Manager', 'A', 'JVM stands for Java Virtual Machine, which executes Java bytecode.', 5),
(1, 'Which keyword is used to create a class in Java?', 'create', 'class', 'new', 'define', 'B', 'The "class" keyword is used to define a class in Java.', 5),
(1, 'What is the entry point of a Java application?', 'start() method', 'main() method', 'run() method', 'init() method', 'B', 'The main() method is the entry point of any Java application.', 5);

-- Sample questions for Database Concepts quiz (quiz_id = 2)
INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_answer, explanation, points) VALUES
(2, 'What does SQL stand for?', 'Structured Query Language', 'Simple Query Language', 'Standard Query Language', 'System Query Language', 'A', 'SQL stands for Structured Query Language.', 10),
(2, 'Which SQL command is used to retrieve data from a database?', 'GET', 'SELECT', 'FETCH', 'RETRIEVE', 'B', 'SELECT is the SQL command used to retrieve data from a database.', 10),
(2, 'What is a primary key?', 'A key that opens the database', 'A unique identifier for each record', 'The first column in a table', 'A password for the database', 'B', 'A primary key uniquely identifies each record in a table.', 10),
(2, 'Which normal form eliminates partial dependencies?', '1NF', '2NF', '3NF', 'BCNF', 'B', 'Second Normal Form (2NF) eliminates partial dependencies.', 15),
(2, 'What is the purpose of an index in a database?', 'To count records', 'To improve query performance', 'To backup data', 'To encrypt data', 'B', 'Indexes improve query performance by providing faster data access paths.', 10);

-- Sample questions for Web Development quiz (quiz_id = 4)
INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_answer, explanation, points) VALUES
(4, 'What does HTML stand for?', 'Hyper Text Markup Language', 'High Tech Modern Language', 'Home Tool Markup Language', 'Hyperlink and Text Markup Language', 'A', 'HTML stands for Hyper Text Markup Language.', 5),
(4, 'Which HTML tag is used to create a hyperlink?', '<link>', '<a>', '<href>', '<url>', 'B', 'The <a> tag is used to create hyperlinks in HTML.', 5),
(4, 'What does CSS stand for?', 'Computer Style Sheets', 'Creative Style Sheets', 'Cascading Style Sheets', 'Colorful Style Sheets', 'C', 'CSS stands for Cascading Style Sheets.', 5),
(4, 'Which JavaScript method is used to write content to the HTML document?', 'document.write()', 'document.output()', 'document.print()', 'document.display()', 'A', 'document.write() is used to write content directly to the HTML document.', 5);

-- Update quiz question counts
UPDATE quizzes SET total_questions = (SELECT COUNT(*) FROM questions WHERE questions.quiz_id = quizzes.quiz_id);

-- Sample results (some users have taken quizzes)
INSERT INTO results (user_id, quiz_id, score, total_questions, correct_answers, wrong_answers, percentage, start_time, end_time, time_taken, status) VALUES
(2, 1, 20, 5, 4, 1, 80.00, '2024-01-15 10:00:00', '2024-01-15 10:15:00', 900, 'COMPLETED'),
(3, 1, 25, 5, 5, 0, 100.00, '2024-01-15 11:00:00', '2024-01-15 11:12:00', 720, 'COMPLETED'),
(4, 1, 15, 5, 3, 2, 60.00, '2024-01-15 14:00:00', '2024-01-15 14:18:00', 1080, 'COMPLETED'),
(2, 2, 35, 5, 3, 2, 60.00, '2024-01-16 09:00:00', '2024-01-16 09:25:00', 1500, 'COMPLETED'),
(3, 4, 15, 4, 3, 1, 75.00, '2024-01-16 15:00:00', '2024-01-16 15:10:00', 600, 'COMPLETED');

-- Sample attendance records
INSERT INTO attendance (user_id, quiz_id, attendance_date, status, marked_by, notes) VALUES
(2, 1, '2024-01-15', 'PRESENT', 1, 'Attended Java Basics quiz'),
(3, 1, '2024-01-15', 'PRESENT', 1, 'Attended Java Basics quiz'),
(4, 1, '2024-01-15', 'PRESENT', 1, 'Attended Java Basics quiz'),
(2, 2, '2024-01-16', 'PRESENT', 1, 'Attended Database Concepts quiz'),
(3, 4, '2024-01-16', 'PRESENT', 5, 'Attended Web Development quiz'),
(4, NULL, '2024-01-17', 'ABSENT', 1, 'Manual attendance marking'),
(2, NULL, '2024-01-18', 'PRESENT', 1, 'Manual attendance marking'),
(3, NULL, '2024-01-18', 'PRESENT', 1, 'Manual attendance marking'),
(4, NULL, '2024-01-18', 'LATE', 1, 'Arrived 10 minutes late');

-- Create a view for better attendance display with usernames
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

-- Create indexes for better performance
CREATE INDEX idx_quiz_created_by ON quizzes(created_by);
CREATE INDEX idx_question_quiz_id ON questions(quiz_id);
CREATE INDEX idx_result_user_quiz ON results(user_id, quiz_id);
CREATE INDEX idx_result_quiz_id ON results(quiz_id);
CREATE INDEX idx_result_status ON results(status);
CREATE INDEX idx_results_user_quiz ON results(user_id, quiz_id);
CREATE INDEX idx_results_percentage_desc ON results(percentage DESC);
CREATE INDEX idx_quizzes_title ON quizzes(title);

-- Enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

COMMIT;

-- Display success message
SELECT 'Database setup completed successfully!' as Status;
SELECT 'Sample data inserted for testing.' as Info;
SELECT CONCAT('Total Users: ', COUNT(*)) as Users FROM users;
SELECT CONCAT('Total Quizzes: ', COUNT(*)) as Quizzes FROM quizzes;
SELECT CONCAT('Total Questions: ', COUNT(*)) as Questions FROM questions;
SELECT CONCAT('Total Results: ', COUNT(*)) as Results FROM results;
