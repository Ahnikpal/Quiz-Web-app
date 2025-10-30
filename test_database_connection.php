<?php
header('Content-Type: application/json');

$host = 'localhost';
$dbname = 'quizdb';
$username = 'root';
$password = '';

try {
    $pdo = new PDO("mysql:host=$host;dbname=$dbname", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    // Test screenshot_logs table
    $stmt = $pdo->query("SELECT COUNT(*) as count FROM screenshot_logs");
    $count = $stmt->fetch()['count'];
    
    // Test insert
    $stmt = $pdo->prepare("INSERT INTO screenshot_logs (username, full_name, timestamp, page, user_agent) VALUES (?, ?, ?, ?, ?)");
    $result = $stmt->execute(['test_user', 'Test User', date('Y-m-d H:i:s'), 'test-page', 'Test Agent']);
    
    if ($result) {
        $insertId = $pdo->lastInsertId();
        // Clean up test record
        $pdo->exec("DELETE FROM screenshot_logs WHERE id = $insertId");
        
        echo json_encode([
            'status' => 'SUCCESS',
            'message' => 'Database connection and screenshot logging working perfectly!',
            'existing_logs' => $count,
            'test_insert' => 'SUCCESS'
        ]);
    } else {
        echo json_encode([
            'status' => 'ERROR',
            'message' => 'Could not insert test record'
        ]);
    }
    
} catch(PDOException $e) {
    echo json_encode([
        'status' => 'ERROR',
        'message' => 'Database connection failed: ' . $e->getMessage()
    ]);
}
?>
