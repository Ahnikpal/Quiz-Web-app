<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

// Database connection
$host = 'localhost';
$dbname = 'quizdb';
$username = 'root';
$password = '';

$debug = [];
$debug['timestamp'] = date('Y-m-d H:i:s');

try {
    $pdo = new PDO("mysql:host=$host;dbname=$dbname", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    $debug['database_connection'] = 'SUCCESS';
    
    // Check if database exists
    $stmt = $pdo->query("SELECT DATABASE()");
    $debug['current_database'] = $stmt->fetchColumn();
    
    // Check if tables exist
    $tables = ['users', 'quizzes', 'questions', 'results', 'attendance', 'screenshot_logs'];
    $debug['tables'] = [];
    
    foreach ($tables as $table) {
        try {
            $stmt = $pdo->query("SHOW TABLES LIKE '$table'");
            $exists = $stmt->rowCount() > 0;
            $debug['tables'][$table] = $exists ? 'EXISTS' : 'MISSING';
            
            if ($exists) {
                // Get table structure
                $stmt = $pdo->query("DESCRIBE $table");
                $debug['table_structure'][$table] = $stmt->fetchAll(PDO::FETCH_ASSOC);
                
                // Get row count
                $stmt = $pdo->query("SELECT COUNT(*) FROM $table");
                $debug['table_counts'][$table] = $stmt->fetchColumn();
            }
        } catch (Exception $e) {
            $debug['tables'][$table] = 'ERROR: ' . $e->getMessage();
        }
    }
    
    // Test screenshot logging
    if (isset($debug['tables']['screenshot_logs']) && $debug['tables']['screenshot_logs'] === 'EXISTS') {
        try {
            $testData = [
                'username' => 'debug_test',
                'full_name' => 'Debug Test User',
                'timestamp' => date('Y-m-d H:i:s'),
                'page' => 'debug-page',
                'user_agent' => 'Debug Agent'
            ];
            
            $stmt = $pdo->prepare("INSERT INTO screenshot_logs (username, full_name, timestamp, page, user_agent) VALUES (?, ?, ?, ?, ?)");
            $result = $stmt->execute([$testData['username'], $testData['full_name'], $testData['timestamp'], $testData['page'], $testData['user_agent']]);
            
            if ($result) {
                $debug['screenshot_test'] = 'SUCCESS - Test record inserted with ID: ' . $pdo->lastInsertId();
                
                // Clean up test record
                $pdo->exec("DELETE FROM screenshot_logs WHERE username = 'debug_test'");
            } else {
                $debug['screenshot_test'] = 'FAILED - Could not insert test record';
            }
        } catch (Exception $e) {
            $debug['screenshot_test'] = 'ERROR: ' . $e->getMessage();
        }
    } else {
        $debug['screenshot_test'] = 'SKIPPED - screenshot_logs table does not exist';
    }
    
} catch(PDOException $e) {
    $debug['database_connection'] = 'FAILED: ' . $e->getMessage();
}

// Check PHP configuration
$debug['php_info'] = [
    'version' => phpversion(),
    'pdo_mysql' => extension_loaded('pdo_mysql') ? 'ENABLED' : 'DISABLED',
    'json' => extension_loaded('json') ? 'ENABLED' : 'DISABLED'
];

// Check file permissions
$debug['file_permissions'] = [
    'api.php' => is_readable('api.php') ? 'READABLE' : 'NOT READABLE',
    'app.js' => is_readable('app.js') ? 'READABLE' : 'NOT READABLE'
];

echo json_encode($debug, JSON_PRETTY_PRINT);
?>
