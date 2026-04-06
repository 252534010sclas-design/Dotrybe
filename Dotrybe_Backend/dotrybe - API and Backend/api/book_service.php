<?php
header("Content-Type: application/json");
require "db.php";

$data = json_decode(file_get_contents("php://input"), true);

$user_id    = $data['user_id'] ?? 0;
$service_id = $data['service_id'] ?? 0;

if ($user_id == 0 || $service_id == 0) {
    echo json_encode([
        "status" => false,
        "message" => "User ID and Service ID required"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO bookings (user_id, service_id) VALUES (?, ?)"
);
$stmt->bind_param("ii", $user_id, $service_id);

if ($stmt->execute()) {
    echo json_encode([
        "status" => true,
        "message" => "Service booked successfully"
    ]);
} else {
    echo json_encode([
        "status" => false,
        "message" => "Booking failed"
    ]);
}
