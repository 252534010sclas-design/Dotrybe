<?php
// Return clean JSON responses; prevent PHP warnings from polluting output
ini_set('display_errors', 0);
error_reporting(0);
ob_start();
header("Content-Type: application/json; charset=utf-8");
require "db.php";

// Ensure legacy/global connection or call connectDB() if available
if (!isset($conn) && function_exists('connectDB')) {
    $conn = connectDB();
}

try {
    $data = json_decode(file_get_contents("php://input"), true);

    $email       = trim($data['email'] ?? '');
    $newPassword = $data['new_password'] ?? '';
    $token       = trim($data['token'] ?? '');

    if ($email == "" || $newPassword == "") {
        http_response_code(400);
        echo json_encode([
            "status" => false,
            "message" => "Email and new password are required"
        ]);
        ob_end_flush();
        exit;
    }

    if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        http_response_code(400);
        echo json_encode([
            "status" => false,
            "message" => "Invalid email address"
        ]);
        ob_end_flush();
        exit;
    }

    if (strlen($newPassword) < 6) {
        http_response_code(400);
        echo json_encode([
            "status" => false,
            "message" => "Password must be at least 6 characters"
        ]);
        ob_end_flush();
        exit;
    }

    // Check if user exists
    $stmt = $conn->prepare("SELECT id FROM users WHERE email = ?");
    if (!$stmt) throw new Exception('Prepare failed: ' . $conn->error);
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows == 0) {
        http_response_code(404);
        echo json_encode([
            "status" => false,
            "message" => "User not found"
        ]);
        $stmt->close();
        ob_end_flush();
        exit;
    }

    // Verify token
    if (empty($token)) {
        http_response_code(400);
        echo json_encode(["status" => false, "message" => "Reset token is required. Please request a password reset first."]);
        $stmt->close();
        ob_end_flush();
        exit;
    }

    $userRow = $result->fetch_assoc();
    $userId = (int)$userRow['id'];

    // Find latest reset record for this user
    $check = $conn->prepare("SELECT token_hash, expires_at FROM password_resets WHERE user_id = ? ORDER BY id DESC LIMIT 1");
    if (!$check) throw new Exception('Prepare failed: ' . $conn->error);
    $check->bind_param('i', $userId);
    $check->execute();
    $cres = $check->get_result();
    if ($cres->num_rows == 0) {
        http_response_code(400);
        echo json_encode(["status" => false, "message" => "No reset request found. Please request a reset first."]);
        $check->close();
        $stmt->close();
        ob_end_flush();
        exit;
    }

    $r = $cres->fetch_assoc();
    $tokenHash = $r['token_hash'];
    $expiresAt = (int)$r['expires_at'];
    if (time() > $expiresAt) {
        http_response_code(400);
        echo json_encode(["status" => false, "message" => "Reset token expired. Please request a new password reset."]);
        $check->close();
        $stmt->close();
        ob_end_flush();
        exit;
    }

    if (!password_verify($token, $tokenHash)) {
        http_response_code(400);
        echo json_encode(["status" => false, "message" => "Invalid reset token."]);
        $check->close();
        $stmt->close();
        ob_end_flush();
        exit;
    }

    // Hash new password
    $hashedPassword = password_hash($newPassword, PASSWORD_DEFAULT);

    // Update password
    $update = $conn->prepare("UPDATE users SET password = ? WHERE email = ?");
    if (!$update) throw new Exception('Prepare failed: ' . $conn->error);
    $update->bind_param("ss", $hashedPassword, $email);

    if ($update->execute()) {
        // delete all reset tokens for user to prevent reuse
        $del = $conn->prepare("DELETE FROM password_resets WHERE user_id = ?");
        if ($del) { $del->bind_param('i', $userId); $del->execute(); $del->close(); }

        echo json_encode([
            "status" => true,
            "message" => "Password reset successful"
        ]);
    } else {
        http_response_code(500);
        echo json_encode([
            "status" => false,
            "message" => "Failed to reset password"
        ]);
    }

    $update->close();
    $stmt->close();
    if (isset($conn) && is_object($conn)) $conn->close();

} catch (Exception $e) {
    http_response_code(500);
    echo json_encode([
        "status" => false,
        "message" => "Server error: " . $e->getMessage()
    ]);
}

// Flush and end buffering to ensure only JSON is returned
ob_end_flush();
exit;
