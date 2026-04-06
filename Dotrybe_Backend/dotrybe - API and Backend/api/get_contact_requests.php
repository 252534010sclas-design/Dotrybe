<?php
header("Content-Type: application/json");
require "db.php";

$result = $conn->query(
    "SELECT id, name, email, message, status, created_at
     FROM contact_requests
     ORDER BY created_at DESC"
);

$requests = [];

while ($row = $result->fetch_assoc()) {
    $requests[] = [
        "id" => $row['id'],
        "name" => $row['name'],
        "email" => $row['email'],
        "message" => $row['message'],
        "status" => $row['status'],
        "timestamp" => strtotime($row['created_at']) * 1000
    ];
}

echo json_encode([
    "status" => true,
    "requests" => $requests
]);
