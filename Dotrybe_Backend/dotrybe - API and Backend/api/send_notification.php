<?php
header("Content-Type: application/json");
require "db.php";

$data = json_decode(file_get_contents("php://input"), true);

$title       = trim($data['title'] ?? '');
$description = trim($data['description'] ?? '');
$audience    = $data['audience'] ?? 'all';

if ($title == "" || $description == "") {
    echo json_encode([
        "status" => false,
        "message" => "Title and description required"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO notifications (title, description, audience) VALUES (?, ?, ?)"
);
$stmt->bind_param("sss", $title, $description, $audience);

if ($stmt->execute()) {
    echo json_encode([
        "status" => true,
        "message" => "Notification sent successfully"
    ]);
} else {
    echo json_encode([
        "status" => false,
        "message" => "Failed to send notification"
    ]);
}
