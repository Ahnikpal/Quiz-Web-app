<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

// Database connection (same as your Java app)
$host = 'localhost';
$dbname = 'quizdb';
$username = 'root';
$password = '';

try {
    $pdo = new PDO("mysql:host=$host;dbname=$dbname", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch(PDOException $e) {
    echo json_encode(['error' => 'Database connection failed', 'success' => false]);
    exit;
}

$action = $_GET['action'] ?? '';
$method = $_SERVER['REQUEST_METHOD'];

// Handle POST data
$input = json_decode(file_get_contents('php://input'), true);

switch($action) {
    case 'login':
        if ($method === 'POST') {
            $user = $input['username'] ?? '';
            $pass = $input['password'] ?? '';
            $role = $input['role'] ?? '';
            
            $stmt = $pdo->prepare("SELECT user_id, username, email, full_name FROM users WHERE username = ? AND password = ?");
            $stmt->execute([$user, $pass]);
            $userData = $stmt->fetch(PDO::FETCH_ASSOC);
            
            if ($userData) {
                // Update last login
                $updateStmt = $pdo->prepare("UPDATE users SET last_login = NOW() WHERE user_id = ?");
                $updateStmt->execute([$userData['user_id']]);
                
                echo json_encode([
                    'success' => true,
                    'user' => [
                        'user_id' => $userData['user_id'],
                        'username' => $userData['username'],
                        'email' => $userData['email'],
                        'full_name' => $userData['full_name'],
                        'role' => $role
                    ]
                ]);
            } else {
                echo json_encode(['success' => false, 'message' => 'Invalid credentials']);
            }
        }
        break;
        
    case 'register':
        if ($method === 'POST') {
            $user = $input['username'] ?? '';
            $email = $input['email'] ?? '';
            $pass = $input['password'] ?? '';
            $fullName = $input['full_name'] ?? $user;
            
            // Check if username exists
            $checkStmt = $pdo->prepare("SELECT user_id FROM users WHERE username = ? OR email = ?");
            $checkStmt->execute([$user, $email]);
            
            if ($checkStmt->fetch()) {
                echo json_encode(['success' => false, 'message' => 'Username or email already exists']);
            } else {
                $stmt = $pdo->prepare("INSERT INTO users (username, email, password, full_name) VALUES (?, ?, ?, ?)");
                if ($stmt->execute([$user, $email, $pass, $fullName])) {
                    echo json_encode(['success' => true, 'message' => 'Registration successful']);
                } else {
                    echo json_encode(['success' => false, 'message' => 'Registration failed']);
                }
            }
        }
        break;
        
    case 'createQuiz':
        if ($method === 'POST') {
            $title = $input['title'] ?? '';
            $description = $input['description'] ?? '';
            $timeLimit = $input['time_limit'] ?? 10;
            $difficulty = $input['difficulty'] ?? 'MEDIUM';
            $createdBy = $input['created_by'] ?? 1;
            $questions = $input['questions'] ?? [];
            
            try {
                $pdo->beginTransaction();
                
                // Insert quiz
                $stmt = $pdo->prepare("INSERT INTO quizzes (title, description, created_by, time_limit, difficulty, total_questions) VALUES (?, ?, ?, ?, ?, ?)");
                $stmt->execute([$title, $description, $createdBy, $timeLimit, $difficulty, count($questions)]);
                $quizId = $pdo->lastInsertId();
                
                // Insert questions
                foreach ($questions as $q) {
                    $questionType = $q['type'] ?? 'multiple-choice';
                    
                    if ($questionType === 'multiple-choice') {
                        $qStmt = $pdo->prepare("INSERT INTO questions (quiz_id, question_text, question_type, option_a, option_b, option_c, option_d, correct_answer, points) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
                        $qStmt->execute([
                            $quizId,
                            $q['question'],
                            $questionType,
                            $q['options'][0],
                            $q['options'][1], 
                            $q['options'][2],
                            $q['options'][3],
                            $q['correct'],
                            $q['points'] ?? 1
                        ]);
                    } else if ($questionType === 'fill-blank') {
                        $correctAnswers = is_array($q['correct_answers']) ? implode('|', $q['correct_answers']) : $q['correct_answers'];
                        $caseSensitive = $q['case_sensitive'] ?? false;
                        
                        $qStmt = $pdo->prepare("INSERT INTO questions (quiz_id, question_text, question_type, correct_answers, case_sensitive, points) VALUES (?, ?, ?, ?, ?, ?)");
                        $qStmt->execute([
                            $quizId,
                            $q['question'],
                            $questionType,
                            $correctAnswers,
                            $caseSensitive,
                            $q['points'] ?? 1
                        ]);
                    }
                }
                
                $pdo->commit();
                echo json_encode(['success' => true, 'quiz_id' => $quizId]);
            } catch (Exception $e) {
                $pdo->rollBack();
                echo json_encode(['success' => false, 'message' => 'Failed to create quiz']);
            }
        }
        break;
        
    case 'submitQuiz':
        if ($method === 'POST') {
            $userId = $input['user_id'] ?? 0;
            $quizId = $input['quiz_id'] ?? 0;
            $answers = $input['answers'] ?? [];
            $timeTaken = $input['time_taken'] ?? 0;
            
            try {
                // Get quiz questions
                $stmt = $pdo->prepare("SELECT question_id, correct_answer, points FROM questions WHERE quiz_id = ?");
                $stmt->execute([$quizId]);
                $questions = $stmt->fetchAll(PDO::FETCH_ASSOC);
                
                $score = 0;
                $correctCount = 0;
                $totalQuestions = count($questions);
                
                // Calculate score
                foreach ($questions as $i => $question) {
                    if (isset($answers[$i]) && $answers[$i] === $question['correct_answer']) {
                        $score += $question['points'];
                        $correctCount++;
                    }
                }
                
                $percentage = $totalQuestions > 0 ? ($correctCount / $totalQuestions) * 100 : 0;
                
                // Insert result
                $resultStmt = $pdo->prepare("INSERT INTO results (user_id, quiz_id, score, total_questions, correct_answers, wrong_answers, percentage, time_taken, status, end_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'COMPLETED', NOW())");
                $resultStmt->execute([$userId, $quizId, $score, $totalQuestions, $correctCount, $totalQuestions - $correctCount, $percentage, $timeTaken]);
                
                echo json_encode([
                    'success' => true,
                    'score' => $score,
                    'correct' => $correctCount,
                    'total' => $totalQuestions,
                    'percentage' => $percentage
                ]);
            } catch (Exception $e) {
                echo json_encode(['success' => false, 'message' => 'Failed to submit quiz']);
            }
        }
        break;
        
    case 'updateQuiz':
        if ($method === 'POST') {
            $quizId = $input['quiz_id'] ?? 0;
            $title = $input['title'] ?? '';
            $description = $input['description'] ?? '';
            $timeLimit = $input['time_limit'] ?? 10;
            $questions = $input['questions'] ?? [];
            
            try {
                $pdo->beginTransaction();
                
                // Update quiz
                $stmt = $pdo->prepare("UPDATE quizzes SET title = ?, description = ?, time_limit = ?, total_questions = ? WHERE quiz_id = ?");
                $stmt->execute([$title, $description, $timeLimit, count($questions), $quizId]);
                
                // Delete existing questions
                $deleteStmt = $pdo->prepare("DELETE FROM questions WHERE quiz_id = ?");
                $deleteStmt->execute([$quizId]);
                
                // Insert updated questions
                foreach ($questions as $q) {
                    $qStmt = $pdo->prepare("INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_answer, points) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
                    $qStmt->execute([
                        $quizId,
                        $q['question'],
                        $q['options'][0],
                        $q['options'][1], 
                        $q['options'][2],
                        $q['options'][3],
                        $q['correct'],
                        $q['points'] ?? 1
                    ]);
                }
                
                $pdo->commit();
                echo json_encode(['success' => true, 'message' => 'Quiz updated successfully']);
            } catch (Exception $e) {
                $pdo->rollBack();
                echo json_encode(['success' => false, 'message' => 'Failed to update quiz: ' . $e->getMessage()]);
            }
        }
        break;
        
    case 'deleteQuiz':
        if ($method === 'POST') {
            $quizId = $input['quiz_id'] ?? 0;
            
            try {
                $pdo->beginTransaction();
                
                // Delete questions first (foreign key constraint)
                $deleteQuestionsStmt = $pdo->prepare("DELETE FROM questions WHERE quiz_id = ?");
                $deleteQuestionsStmt->execute([$quizId]);
                
                // Delete results for this quiz
                $deleteResultsStmt = $pdo->prepare("DELETE FROM results WHERE quiz_id = ?");
                $deleteResultsStmt->execute([$quizId]);
                
                // Delete quiz
                $deleteQuizStmt = $pdo->prepare("DELETE FROM quizzes WHERE quiz_id = ?");
                $deleteQuizStmt->execute([$quizId]);
                
                $pdo->commit();
                echo json_encode(['success' => true, 'message' => 'Quiz deleted successfully']);
            } catch (Exception $e) {
                $pdo->rollBack();
                echo json_encode(['success' => false, 'message' => 'Failed to delete quiz: ' . $e->getMessage()]);
            }
        }
        break;
        
    case 'markAttendance':
        if ($method === 'POST') {
            $userId = $input['user_id'] ?? 0;
            $quizId = $input['quiz_id'] ?? null;
            $status = $input['status'] ?? 'PRESENT';
            $markedBy = $input['marked_by'] ?? 1;
            $notes = $input['notes'] ?? '';
            $date = $input['date'] ?? date('Y-m-d');
            
            try {
                // Check if attendance table has the standard columns or simplified columns
                $columns = $pdo->query("SHOW COLUMNS FROM attendance")->fetchAll(PDO::FETCH_COLUMN);
                
                if (in_array('attendance_date', $columns)) {
                    // Standard table structure
                    $stmt = $pdo->prepare("INSERT INTO attendance (user_id, quiz_id, attendance_date, status, marked_by, notes) VALUES (?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE status = ?, marked_by = ?, notes = ?");
                    $stmt->execute([$userId, $quizId, $date, $status, $markedBy, $notes, $status, $markedBy, $notes]);
                } else {
                    // Simple table structure
                    $stmt = $pdo->prepare("INSERT INTO attendance (user_id, quiz_id, date, status, marked_by, notes) VALUES (?, ?, ?, ?, ?, ?)");
                    $stmt->execute([$userId, $quizId, $date, $status, $markedBy, $notes]);
                }
                
                echo json_encode(['success' => true, 'message' => 'Attendance marked successfully']);
            } catch (Exception $e) {
                echo json_encode(['success' => false, 'message' => 'Failed to mark attendance: ' . $e->getMessage()]);
            }
        }
        break;
        
    case 'getAttendance':
        $date = $_GET['date'] ?? date('Y-m-d');
        
        try {
            // Try to use attendance view first (shows usernames)
            $stmt = $pdo->prepare("SELECT * FROM attendance_view WHERE attendance_date = ? ORDER BY student_name");
            $stmt->execute([$date]);
            $attendance = $stmt->fetchAll(PDO::FETCH_ASSOC);
            
            if (empty($attendance)) {
                // Fallback to regular table with joins
                $columns = $pdo->query("SHOW COLUMNS FROM attendance")->fetchAll(PDO::FETCH_COLUMN);
                
                if (in_array('attendance_date', $columns)) {
                    // Standard table structure
                    $stmt = $pdo->prepare("SELECT a.*, u.username, u.full_name FROM attendance a JOIN users u ON a.user_id = u.user_id WHERE a.attendance_date = ? ORDER BY u.username");
                } else {
                    // Simple table structure
                    $stmt = $pdo->prepare("SELECT a.*, u.username, u.full_name FROM attendance a JOIN users u ON a.user_id = u.user_id WHERE a.date = ? ORDER BY u.username");
                }
                
                $stmt->execute([$date]);
                $attendance = $stmt->fetchAll(PDO::FETCH_ASSOC);
            }
            
            echo json_encode($attendance);
        } catch (Exception $e) {
            echo json_encode(['error' => 'Failed to get attendance: ' . $e->getMessage()]);
        }
        break;
        
    case 'getAttendanceView':
        // Get all attendance records with usernames
        try {
            $stmt = $pdo->query("SELECT * FROM attendance_view ORDER BY attendance_date DESC, student_name");
            $attendance = $stmt->fetchAll(PDO::FETCH_ASSOC);
            echo json_encode($attendance);
        } catch (Exception $e) {
            echo json_encode(['error' => 'Failed to get attendance view: ' . $e->getMessage()]);
        }
        break;
        
    case 'getStudents':
        $stmt = $pdo->query("SELECT user_id, username, email, full_name FROM users ORDER BY username");
        $students = $stmt->fetchAll(PDO::FETCH_ASSOC);
        echo json_encode($students);
        break;
        
    case 'getQuizzes':
        $stmt = $pdo->query("SELECT quiz_id, title, description, difficulty, total_questions, time_limit FROM quizzes WHERE is_active = 1");
        $quizzes = $stmt->fetchAll(PDO::FETCH_ASSOC);
        echo json_encode($quizzes);
        break;
        
    case 'getQuiz':
        $id = $_GET['id'] ?? 0;
        $stmt = $pdo->prepare("SELECT * FROM quizzes WHERE quiz_id = ? AND is_active = 1");
        $stmt->execute([$id]);
        $quiz = $stmt->fetch(PDO::FETCH_ASSOC);
        echo json_encode($quiz);
        break;
        
    case 'getQuestions':
        $quizId = $_GET['quiz_id'] ?? 0;
        $stmt = $pdo->prepare("SELECT question_id, question_text, option_a, option_b, option_c, option_d, points FROM questions WHERE quiz_id = ?");
        $stmt->execute([$quizId]);
        $questions = $stmt->fetchAll(PDO::FETCH_ASSOC);
        echo json_encode($questions);
        break;
        
    case 'getResults':
        $stmt = $pdo->query("SELECT r.*, u.username, q.title as quiz_title FROM results r JOIN users u ON r.user_id = u.user_id JOIN quizzes q ON r.quiz_id = q.quiz_id ORDER BY r.percentage DESC LIMIT 10");
        $results = $stmt->fetchAll(PDO::FETCH_ASSOC);
        echo json_encode($results);
        break;
        
    case 'getStats':
        $stats = [];
        
        // Total attempts
        $stmt = $pdo->query("SELECT COUNT(*) as total FROM results");
        $stats['totalAttempts'] = $stmt->fetch()['total'];
        
        // Average score
        $stmt = $pdo->query("SELECT AVG(percentage) as avg_score FROM results WHERE status = 'COMPLETED'");
        $stats['avgScore'] = round($stmt->fetch()['avg_score'], 1);
        
        // Highest score
        $stmt = $pdo->query("SELECT MAX(percentage) as max_score FROM results");
        $stats['maxScore'] = $stmt->fetch()['max_score'];
        
        // Average time
        $stmt = $pdo->query("SELECT AVG(time_taken) as avg_time FROM results WHERE status = 'COMPLETED'");
        $stats['avgTime'] = round($stmt->fetch()['avg_time'] / 60, 1); // Convert to minutes
        
        echo json_encode($stats);
        break;
        
    case 'logScreenshot':
        if ($method === 'POST') {
            $username = $input['username'] ?? '';
            $fullName = $input['fullName'] ?? $input['full_name'] ?? '';
            $timestamp = $input['timestamp'] ?? date('Y-m-d H:i:s');
            $page = $input['page'] ?? '';
            $userAgent = $input['userAgent'] ?? '';
            
            // Debug logging
            error_log("Screenshot log request - Username: $username, Full Name: $fullName, Page: $page");
            
            try {
                // Create screenshot_logs table if it doesn't exist
                $createTable = "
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
                )";
                $pdo->exec($createTable);
                
                // Insert screenshot log
                $stmt = $pdo->prepare("INSERT INTO screenshot_logs (username, full_name, timestamp, page, user_agent) VALUES (?, ?, ?, ?, ?)");
                $result = $stmt->execute([$username, $fullName, $timestamp, $page, $userAgent]);
                
                if ($result) {
                    echo json_encode(['success' => true, 'message' => 'Screenshot logged successfully', 'id' => $pdo->lastInsertId()]);
                } else {
                    echo json_encode(['success' => false, 'message' => 'Failed to insert screenshot log']);
                }
            } catch (Exception $e) {
                error_log("Screenshot logging error: " . $e->getMessage());
                echo json_encode(['success' => false, 'message' => 'Failed to log screenshot: ' . $e->getMessage()]);
            }
        }
        break;
        
    case 'getScreenshotLogs':
        try {
            $stmt = $pdo->query("SELECT * FROM screenshot_logs ORDER BY created_at DESC LIMIT 50");
            $logs = $stmt->fetchAll(PDO::FETCH_ASSOC);
            echo json_encode($logs);
        } catch (Exception $e) {
            echo json_encode(['error' => 'Failed to get screenshot logs: ' . $e->getMessage()]);
        }
        break;
        
    case 'clearScreenshotLogs':
        if ($method === 'POST') {
            try {
                $pdo->exec("DELETE FROM screenshot_logs");
                echo json_encode(['success' => true, 'message' => 'Screenshot logs cleared']);
            } catch (Exception $e) {
                echo json_encode(['success' => false, 'message' => 'Failed to clear logs: ' . $e->getMessage()]);
            }
        }
        break;
        
    default:
        echo json_encode(['error' => 'Invalid action']);
        break;
}
?>
