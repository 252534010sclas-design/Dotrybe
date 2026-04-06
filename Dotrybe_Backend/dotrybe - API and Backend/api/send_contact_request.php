<?php
header("Content-Type: application/json");
require "db.php";

$data = json_decode(file_get_contents("php://input"), true);

$name    = trim($data['name'] ?? '');
$email   = trim($data['email'] ?? '');
$message = trim($data['message'] ?? '');
$user_id = $data['user_id'] ?? null;

if ($name == "" || $email == "" || $message == "") {
    echo json_encode([
        "status" => false,
        "message" => "All fields are required"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO contact_requests (user_id, name, email, message)
     VALUES (?, ?, ?, ?)"
);
$stmt->bind_param("isss", $user_id, $name, $email, $message);

if ($stmt->execute()) {
    echo json_encode([
        "status" => true,
        "message" => "Message sent successfully"
    ]);
} else {
    echo json_encode([
        "status" => false,
        "message" => "Failed to send message"
    ]);
}
