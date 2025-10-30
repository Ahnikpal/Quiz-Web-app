<?php
// Test database connection and data
header('Content-Type: text/html');

echo "<h2>Database Connection Test</h2>";

try {
    $pdo = new PDO("mysql:host=localhost;dbname=quizdb", "root", "");
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    echo "<p style='color: green;'>✅ Database connection successful!</p>";
    
    // Check if tables exist
    $tables = ['users', 'quizzes', 'questions', 'results', 'attendance'];
    foreach ($tables as $table) {
        $stmt = $pdo->query("SHOW TABLES LIKE '$table'");
        if ($stmt->rowCount() > 0) {
            echo "<p style='color: green;'>✅ Table '$table' exists</p>";
            
            // Count records
            $countStmt = $pdo->query("SELECT COUNT(*) as count FROM $table");
            $count = $countStmt->fetch()['count'];
            echo "<p>   - Records in $table: $count</p>";
        } else {
            echo "<p style='color: red;'>❌ Table '$table' missing</p>";
            
            // Create missing attendance table
            if ($table === 'attendance') {
                echo "<p style='color: blue;'>🔧 Creating attendance table...</p>";
                
                try {
                    // Create table without foreign keys first
                    $createAttendance = "
                    CREATE TABLE IF NOT EXISTS attendance (
                        attendance_id INT AUTO_INCREMENT PRIMARY KEY,
                        user_id INT NOT NULL,
                        quiz_id INT NULL,
                        attendance_date DATE NOT NULL,
                        status ENUM('PRESENT', 'ABSENT', 'LATE') DEFAULT 'PRESENT',
                        marked_by INT NOT NULL,
                        marked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        notes TEXT NULL
                    )";
                    
                    $pdo->exec($createAttendance);
                    
                    // Add indexes separately
                    $pdo->exec("CREATE INDEX idx_attendance_user ON attendance(user_id)");
                    $pdo->exec("CREATE INDEX idx_attendance_date ON attendance(attendance_date)");
                    $pdo->exec("CREATE INDEX idx_attendance_quiz ON attendance(quiz_id)");
                    
                    if ($pdo->exec($createAttendance)) {
                        echo "<p style='color: green;'>✅ Attendance table created successfully!</p>";
                        
                        // Create attendance view immediately after table creation
                        try {
                            $createView = "
                            CREATE OR REPLACE VIEW attendance_view AS
                            SELECT 
                                a.attendance_id,
                                u.username AS student_name,
                                u.full_name AS student_full_name,
                                COALESCE(q.title, 'Manual Attendance') AS quiz_title,
                                a.attendance_date,
                                a.status,
                                m.username AS marked_by_teacher,
                                a.marked_at,
                                a.notes
                            FROM attendance a
                            JOIN users u ON a.user_id = u.user_id
                            LEFT JOIN quizzes q ON a.quiz_id = q.quiz_id
                            JOIN users m ON a.marked_by = m.user_id
                            ORDER BY a.attendance_date DESC, u.username
                            ";
                            
                            $pdo->exec($createView);
                            echo "<p style='color: green;'>✅ Attendance view created!</p>";
                        } catch (Exception $e) {
                            echo "<p style='color: orange;'>⚠️ Could not create view: " . $e->getMessage() . "</p>";
                        }
                    } else {
                        echo "<p style='color: red;'>❌ Failed to create attendance table</p>";
                    }
                    
                    // Try simpler version
                    try {
                        $simpleAttendance = "
                        CREATE TABLE attendance (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            user_id INT NOT NULL,
                            quiz_id INT NULL,
                            date DATE NOT NULL,
                            status VARCHAR(20) DEFAULT 'PRESENT',
                            marked_by INT NOT NULL,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            notes TEXT
                        )";
                        
                        $pdo->exec($simpleAttendance);
                        echo "<p style='color: green;'>✅ Simple attendance table created!</p>";
                    } catch (Exception $e2) {
                        echo "<p style='color: red;'>❌ Even simple table failed: " . $e2->getMessage() . "</p>";
                    }
                } catch (Exception $e) {
                    echo "<p style='color: red;'>❌ Failed to create attendance table: " . $e->getMessage() . "</p>";
                    
                    // Try simpler version
                    try {
                        $simpleAttendance = "
                        CREATE TABLE attendance (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            user_id INT NOT NULL,
                            quiz_id INT NULL,
                            date DATE NOT NULL,
                            status VARCHAR(20) DEFAULT 'PRESENT',
                            marked_by INT NOT NULL,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            notes TEXT
                        )";
                        
                        $pdo->exec($simpleAttendance);
                        echo "<p style='color: green;'>✅ Simple attendance table created!</p>";
                    } catch (Exception $e2) {
                        echo "<p style='color: red;'>❌ Even simple table failed: " . $e2->getMessage() . "</p>";
                    }
                }
            }
        }
    }
    
    // Show attendance with usernames
    echo "<h3>Attendance Records (with usernames):</h3>";
    
    // First, try to create the view if it doesn't exist
    try {
        $createView = "
        CREATE OR REPLACE VIEW attendance_view AS
        SELECT 
            a.attendance_id,
            u.username AS student_name,
            u.full_name AS student_full_name,
            COALESCE(q.title, 'Manual Attendance') AS quiz_title,
            a.attendance_date,
            a.status,
            m.username AS marked_by_teacher,
            a.marked_at,
            a.notes
        FROM attendance a
        JOIN users u ON a.user_id = u.user_id
        LEFT JOIN quizzes q ON a.quiz_id = q.quiz_id
        JOIN users m ON a.marked_by = m.user_id
        ORDER BY a.attendance_date DESC, u.username
        ";
        
        $pdo->exec($createView);
        echo "<p style='color: green;'>✅ Attendance view created/updated!</p>";
    } catch (Exception $e) {
        echo "<p style='color: orange;'>⚠️ Could not create view, trying direct query: " . $e->getMessage() . "</p>";
    }
    
    try {
        // Try to use the view first
        $attendanceStmt = $pdo->query("SELECT * FROM attendance_view LIMIT 10");
        $attendanceRecords = $attendanceStmt->fetchAll(PDO::FETCH_ASSOC);
    } catch (Exception $e) {
        // Fallback to direct query with joins
        try {
            $attendanceStmt = $pdo->query("
                SELECT 
                    a.attendance_id,
                    u.username AS student_name,
                    u.full_name AS student_full_name,
                    COALESCE(q.title, 'Manual Attendance') AS quiz_title,
                    a.attendance_date,
                    a.status,
                    m.username AS marked_by_teacher,
                    a.marked_at,
                    a.notes
                FROM attendance a
                JOIN users u ON a.user_id = u.user_id
                LEFT JOIN quizzes q ON a.quiz_id = q.quiz_id
                JOIN users m ON a.marked_by = m.user_id
                ORDER BY a.attendance_date DESC, u.username
                LIMIT 10
            ");
            $attendanceRecords = $attendanceStmt->fetchAll(PDO::FETCH_ASSOC);
            echo "<p style='color: blue;'>ℹ️ Using direct query (view not available)</p>";
        } catch (Exception $e2) {
            $attendanceRecords = [];
            echo "<p style='color: red;'>Could not load attendance: " . $e2->getMessage() . "</p>";
        }
    }
    
    if ($attendanceRecords) {
        echo "<table border='1' style='border-collapse: collapse; width: 100%; margin: 10px 0;'>";
        echo "<tr style='background-color: #f0f0f0;'>";
        echo "<th>Student Name</th><th>Full Name</th><th>Quiz</th><th>Date</th><th>Status</th><th>Marked By</th><th>Notes</th>";
        echo "</tr>";
        
        foreach ($attendanceRecords as $record) {
            echo "<tr>";
            echo "<td><strong>" . htmlspecialchars($record['student_name']) . "</strong></td>";
            echo "<td>" . htmlspecialchars($record['student_full_name']) . "</td>";
            echo "<td>" . htmlspecialchars($record['quiz_title']) . "</td>";
            echo "<td>" . htmlspecialchars($record['attendance_date']) . "</td>";
            echo "<td><span style='color: " . ($record['status'] == 'PRESENT' ? 'green' : ($record['status'] == 'LATE' ? 'orange' : 'red')) . ";'>" . $record['status'] . "</span></td>";
            echo "<td>" . htmlspecialchars($record['marked_by_teacher']) . "</td>";
            echo "<td>" . htmlspecialchars($record['notes']) . "</td>";
            echo "</tr>";
        }
        echo "</table>";
    } else {
        echo "<p>No attendance records found.</p>";
    }
    
    // Test API endpoint
    echo "<h3>Testing API Endpoints:</h3>";
    echo "<p><a href='api.php?action=getQuizzes' target='_blank'>Test getQuizzes API</a></p>";
    echo "<p><a href='test-db.php?setup=1'>Setup Sample Data</a></p>";
    
    // Setup sample data if requested
    if (isset($_GET['setup'])) {
        echo "<h3>Setting up sample data...</h3>";
        
        // Insert sample user
        try {
            $stmt = $pdo->prepare("INSERT IGNORE INTO users (username, email, password, full_name) VALUES (?, ?, ?, ?)");
            $stmt->execute(['teacher1', 'teacher@test.com', 'password123', 'Test Teacher']);
            $stmt->execute(['student1', 'student@test.com', 'password123', 'Test Student']);
            echo "<p style='color: green;'>✅ Sample users created</p>";
        } catch (Exception $e) {
            echo "<p style='color: orange;'>⚠️ Users might already exist</p>";
        }
        
        // Insert sample quiz
        try {
            $stmt = $pdo->prepare("INSERT INTO quizzes (title, description, created_by, time_limit, difficulty, total_questions) VALUES (?, ?, ?, ?, ?, ?)");
            $stmt->execute(['Sample Quiz', 'A test quiz for demonstration', 1, 10, 'EASY', 2]);
            $quizId = $pdo->lastInsertId();
            
            // Insert sample questions
            $stmt = $pdo->prepare("INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_answer, points) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            $stmt->execute([$quizId, 'What is 2 + 2?', '3', '4', '5', '6', 'B', 1]);
            $stmt->execute([$quizId, 'What is the capital of France?', 'London', 'Berlin', 'Paris', 'Madrid', 'C', 1]);
            
            echo "<p style='color: green;'>✅ Sample quiz and questions created</p>";
            
            // Insert sample attendance records
            try {
                $attendanceStmt = $pdo->prepare("INSERT IGNORE INTO attendance (user_id, quiz_id, attendance_date, status, marked_by, notes) VALUES (?, ?, ?, ?, ?, ?)");
                $today = date('Y-m-d');
                $attendanceStmt->execute([1, $quizId, $today, 'PRESENT', 1, 'Auto-marked for sample quiz']);
                $attendanceStmt->execute([2, $quizId, $today, 'PRESENT', 1, 'Auto-marked for sample quiz']);
                echo "<p style='color: green;'>✅ Sample attendance records created</p>";
                
                // Create attendance view for better display
                $createView = "
                CREATE OR REPLACE VIEW attendance_view AS
                SELECT 
                    a.attendance_id,
                    u.username AS student_name,
                    u.full_name AS student_full_name,
                    COALESCE(q.title, 'Manual Attendance') AS quiz_title,
                    a.attendance_date,
                    a.status,
                    m.username AS marked_by_teacher,
                    a.marked_at,
                    a.notes
                FROM attendance a
                JOIN users u ON a.user_id = u.user_id
                LEFT JOIN quizzes q ON a.quiz_id = q.quiz_id
                JOIN users m ON a.marked_by = m.user_id
                ORDER BY a.attendance_date DESC, u.username
                ";
                
                if ($pdo->exec($createView)) {
                    echo "<p style='color: green;'>✅ Attendance view created for better display</p>";
                }
                
            } catch (Exception $e) {
                echo "<p style='color: orange;'>⚠️ Attendance records might already exist</p>";
            }
            
        } catch (Exception $e) {
            echo "<p style='color: red;'>❌ Error creating sample data: " . $e->getMessage() . "</p>";
        }
    }
    
} catch (PDOException $e) {
    echo "<p style='color: red;'>❌ Database connection failed: " . $e->getMessage() . "</p>";
    echo "<p><strong>Solutions:</strong></p>";
    echo "<ul>";
    echo "<li>Make sure XAMPP MySQL is running</li>";
    echo "<li>Check if 'quizdb' database exists</li>";
    echo "<li>Run the database_setup.sql script</li>";
    echo "</ul>";
}
?>

<style>
body { font-family: Arial, sans-serif; margin: 20px; }
h2, h3 { color: #333; }
p { margin: 5px 0; }
a { color: #007cba; text-decoration: none; }
a:hover { text-decoration: underline; }
</style>
