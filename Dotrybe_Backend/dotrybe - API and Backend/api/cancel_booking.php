<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $booking_id = $data['booking_id'] ?? null;
    $user_id = $data['user_id'] ?? null;

    if (!$booking_id || !$user_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'booking_id and user_id are required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        // Verify booking belongs to user
        $verifyStmt = $conn->prepare("SELECT id FROM bookings WHERE id = ? AND user_id = ?");
        $verifyStmt->bind_param("ii", $booking_id, $user_id);
        $verifyStmt->execute();
        
        if ($verifyStmt->get_result()->num_rows === 0) {
            http_response_code(403);
            echo json_encode(['status' => 'error', 'message' => 'Unauthorized']);
            exit;
        }

        // Update booking status to cancelled
        $stmt = $conn->prepare("UPDATE bookings SET status = 'cancelled' WHERE id = ?");
        $stmt->bind_param("i", $booking_id);
        
        if ($stmt->execute()) {
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => 'Booking cancelled successfully'
            ]);
        } else {
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Cancellation failed']);
        }
        
        $stmt->close();
        $verifyStmt->close();
        $conn->close();
    } catch (Exception $e) {
        http_response_code(500);
        echo json_encode(['status' => 'error', 'message' => $e->getMessage()]);
    }
} else {
    http_response_code(405);
    echo json_encode(['status' => 'error', 'message' => 'Method not allowed']);
}
?>
