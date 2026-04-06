<?php
// request_password_reset.php
// Accepts JSON { email: "user@example.com" }
// Generates a one-time token and stores hashed token with expiry in `password_resets` table.

ini_set('display_errors', 0);
error_reporting(0);
ob_start();
header("Content-Type: application/json; charset=utf-8");
require "db.php";

if (!isset($conn) && function_exists('connectDB')) {
    $conn = connectDB();
}

try {
    $data = json_decode(file_get_contents('php://input'), true);
    $email = trim($data['email'] ?? '');
    if ($email == '' || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
        http_response_code(400);
        echo json_encode(["status" => false, "message" => "Valid email is required"]);
        ob_end_flush();
        exit;
    }

    // Find user
    $stmt = $conn->prepare("SELECT id, email FROM users WHERE email = ?");
    if (!$stmt) throw new Exception('Prepare failed: ' . $conn->error);
    $stmt->bind_param('s', $email);
    $stmt->execute();
    $res = $stmt->get_result();
    if ($res->num_rows == 0) {
        // Do not reveal whether the email exists: return success message to avoid account enumeration
        echo json_encode(["status" => true, "message" => "If an account exists for this email, a reset link has been sent."]);
        $stmt->close();
        ob_end_flush();
        exit;
    }

    $user = $res->fetch_assoc();
    $user_id = (int)$user['id'];

    // Ensure password_resets table exists
    $createSql = "CREATE TABLE IF NOT EXISTS password_resets (
        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
        user_id INT NOT NULL,
        token_hash VARCHAR(255) NOT NULL,
        expires_at INT NOT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        INDEX (user_id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
    $conn->query($createSql);

    // Generate secure token
    $token = bin2hex(random_bytes(16)); // 32-char hex
    $tokenHash = password_hash($token, PASSWORD_DEFAULT);
    $expires = time() + 3600; // 1 hour validity

    // Store token
    $ins = $conn->prepare("INSERT INTO password_resets (user_id, token_hash, expires_at) VALUES (?, ?, ?)");
    if (!$ins) throw new Exception('Prepare failed: ' . $conn->error);
    $ins->bind_param('isi', $user_id, $tokenHash, $expires);
    $ins->execute();
    $ins->close();

    // TODO: send email to user with token or a reset link. If mail isn't configured, do NOT return the token in production.
    // For security, we will not return the token in the API response. Operators can check server logs for the token during development.
    error_log("Password reset token for user_id={$user_id}: {$token}");

    echo json_encode(["status" => true, "message" => "If an account exists for this email, a reset link has been sent."]);
    $stmt->close();
    if (isset($conn) && is_object($conn)) $conn->close();

} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["status" => false, "message" => "Server error"]);
}

ob_end_flush();
exit;
