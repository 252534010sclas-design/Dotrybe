<?php
header("Content-Type: application/json");
require "db.php";

$result = $conn->query(
    "SELECT id, title, description as message, UNIX_TIMESTAMP(created_at) * 1000 as timestamp
     FROM notifications
     ORDER BY created_at DESC"
);

$notifications = [];

while ($row = $result->fetch_assoc()) {
    $notifications[] = $row;
}

echo json_encode([
    "status" => true,
    "notifications" => $notifications
]);
