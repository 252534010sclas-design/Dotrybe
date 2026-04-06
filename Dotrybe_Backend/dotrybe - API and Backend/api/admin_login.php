<?php
header("Content-Type: application/json");
require "db.php";

$data = json_decode(file_get_contents("php://input"), true);

$email    = trim($data['email'] ?? '');
$password = $data['password'] ?? '';

$stmt = $conn->prepare(
    "SELECT id, password FROM admins WHERE email = ?"
);
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows == 1) {
    $admin = $result->fetch_assoc();

    if (password_verify($password, $admin['password'])) {
        echo json_encode([
            "status" => true,
            "message" => "Admin login successful",
            "role" => "admin"
        ]);
    } else {
        echo json_encode([
            "status" => false,
            "message" => "Invalid admin password"
        ]);
    }
} else {
    echo json_encode([
        "status" => false,
        "message" => "Admin not found"
    ]);
}
