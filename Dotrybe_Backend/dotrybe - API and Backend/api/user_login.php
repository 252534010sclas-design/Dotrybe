<?php
// Ensure only JSON is emitted
ini_set('display_errors', 0);
error_reporting(0);
header("Content-Type: application/json");
ob_start();
require "db.php";

try {
    $conn = connectDB();

    $data = json_decode(file_get_contents("php://input"), true);

    $email    = trim($data['email'] ?? '');
    $password = $data['password'] ?? '';

    if ($email == "" || $password == "") {
        while (ob_get_level() > 0) { ob_end_clean(); }
        echo json_encode([
            "status" => false,
            "message" => "Email and password required"
        ]);
        exit;
    }

    $stmt = $conn->prepare(
        "SELECT id, name, password FROM users WHERE email = ?"
    );
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result && $result->num_rows == 1) {
        $user = $result->fetch_assoc();

        if (password_verify($password, $user['password'])) {
            while (ob_get_level() > 0) { ob_end_clean(); }
            echo json_encode([
                "status" => true,
                "message" => "Login successful",
                "user" => [
                    "id" => $user['id'],
                    "name" => $user['name'],
                    "email" => $email
                ]
            ]);
        } else {
            while (ob_get_level() > 0) { ob_end_clean(); }
            echo json_encode([
                "status" => false,
                "message" => "Invalid password"
            ]);
        }
    } else {
        while (ob_get_level() > 0) { ob_end_clean(); }
        echo json_encode([
            "status" => false,
            "message" => "User not found"
        ]);
    }

    if (isset($stmt) && is_object($stmt)) { $stmt->close(); }
    $conn->close();

} catch (Exception $e) {
    while (ob_get_level() > 0) { ob_end_clean(); }
    http_response_code(500);
    echo json_encode(['status' => false, 'message' => $e->getMessage()]);
}
