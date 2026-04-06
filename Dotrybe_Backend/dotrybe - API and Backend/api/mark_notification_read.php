<?php
header("Content-Type: application/json");
require "db.php";

$data = json_decode(file_get_contents("php://input"), true);

$user_id         = $data['user_id'] ?? 0;
$notification_id = $data['notification_id'] ?? 0;

if ($user_id == 0 || $notification_id == 0) {
    echo json_encode([
        "status" => false,
        "message" => "User ID and Notification ID required"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO user_notifications (user_id, notification_id, is_read)
     VALUES (?, ?, 1)"
);
$stmt->bind_param("ii", $user_id, $notification_id);

$stmt->execute();

echo json_encode([
    "status" => true,
    "message" => "Notification marked as read"
]);
