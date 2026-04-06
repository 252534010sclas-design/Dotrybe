<?php
header("Content-Type: application/json");
require "db.php";

$user_id = $_GET['user_id'] ?? 0;

if ($user_id == 0) {
    echo json_encode([
        "status" => false,
        "message" => "User ID required"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "SELECT b.id, s.name, b.booking_date, b.status
     FROM bookings b
     JOIN services s ON b.service_id = s.id
     WHERE b.user_id = ?
     ORDER BY b.booking_date DESC"
);

$stmt->bind_param("i", $user_id);
$stmt->execute();
$result = $stmt->get_result();

$bookings = [];

while ($row = $result->fetch_assoc()) {
    $bookings[] = $row;
}

echo json_encode([
    "status" => true,
    "bookings" => $bookings
]);
