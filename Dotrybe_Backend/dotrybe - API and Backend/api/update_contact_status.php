<?php
header("Content-Type: application/json");
require "db.php";

$data = json_decode(file_get_contents("php://input"), true);

$id = $data['id'] ?? 0;

if ($id == 0) {
    echo json_encode([
        "status" => false,
        "message" => "Request ID required"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "UPDATE contact_requests SET status='replied' WHERE id=?"
);
$stmt->bind_param("i", $id);

$stmt->execute();

echo json_encode([
    "status" => true,
    "message" => "Status updated"
]);
