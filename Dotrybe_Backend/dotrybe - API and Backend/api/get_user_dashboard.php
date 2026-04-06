<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $user_id = $data['user_id'] ?? null;

    if (!$user_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'user_id is required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        // Get user info
        $userStmt = $conn->prepare("SELECT name, email, phone FROM users WHERE id = ?");
        $userStmt->bind_param("i", $user_id);
        $userStmt->execute();
        $user = $userStmt->get_result()->fetch_assoc();

        // Get total bookings
        $bookingsCountStmt = $conn->prepare("SELECT COUNT(*) as count FROM bookings WHERE user_id = ?");
        $bookingsCountStmt->bind_param("i", $user_id);
        $bookingsCountStmt->execute();
        $totalBookings = $bookingsCountStmt->get_result()->fetch_assoc()['count'];

        // Get recent bookings
        $recentStmt = $conn->prepare("SELECT id, booking_id, service_name, booking_date, status, price FROM bookings WHERE user_id = ? ORDER BY booking_date DESC LIMIT 5");
        $recentStmt->bind_param("i", $user_id);
        $recentStmt->execute();
        $recentBookings = $recentStmt->get_result()->fetch_all(MYSQLI_ASSOC);

        // Get pending notifications
        $notifStmt = $conn->prepare("SELECT COUNT(*) as count FROM notifications WHERE user_id = ? AND is_read = 0");
        $notifStmt->bind_param("i", $user_id);
        $notifStmt->execute();
        $pendingNotifications = $notifStmt->get_result()->fetch_assoc()['count'];

        http_response_code(200);
        echo json_encode([
            'status' => 'success',
            'data' => [
                'user' => $user,
                'total_bookings' => $totalBookings,
                'pending_notifications' => $pendingNotifications,
                'recent_bookings' => $recentBookings
            ]
        ]);

        $userStmt->close();
        $bookingsCountStmt->close();
        $recentStmt->close();
        $notifStmt->close();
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
