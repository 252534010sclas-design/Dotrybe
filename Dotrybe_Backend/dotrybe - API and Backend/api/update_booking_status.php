<?php
// Ensure JSON-only output with proper error handling
ini_set('display_errors', 0);
error_reporting(0);
header('Content-Type: application/json');
ob_start();
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $booking_id = isset($data['booking_id']) ? (int)$data['booking_id'] : null;
    $status = $data['status'] ?? null;

    if (!$booking_id || !$status) {
        while (ob_get_level() > 0) { ob_end_clean(); }
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'booking_id and status are required']);
        exit;
    }

    $validStatuses = ['pending', 'confirmed', 'completed', 'cancelled'];
    if (!in_array($status, $validStatuses)) {
        while (ob_get_level() > 0) { ob_end_clean(); }
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'Invalid status']);
        exit;
    }

    try {
        $conn = connectDB();
        
        $stmt = $conn->prepare("UPDATE bookings SET status = ? WHERE id = ?");
        if ($stmt === false) throw new Exception('DB prepare failed: ' . $conn->error);
        if (!$stmt->bind_param("si", $status, $booking_id)) {
            throw new Exception('DB bind_param failed: ' . $stmt->error);
        }
        
        if ($stmt->execute()) {
            while (ob_get_level() > 0) { ob_end_clean(); }
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => 'Booking status updated successfully'
            ]);
        } else {
            while (ob_get_level() > 0) { ob_end_clean(); }
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Update failed: ' . $stmt->error]);
        }
        
        $stmt->close();
        $conn->close();
    } catch (Exception $e) {
        while (ob_get_level() > 0) { ob_end_clean(); }
        http_response_code(500);
        echo json_encode(['status' => 'error', 'message' => $e->getMessage()]);
    }
} else {
    while (ob_get_level() > 0) { ob_end_clean(); }
    http_response_code(405);
    echo json_encode(['status' => 'error', 'message' => 'Method not allowed']);
}
?>
