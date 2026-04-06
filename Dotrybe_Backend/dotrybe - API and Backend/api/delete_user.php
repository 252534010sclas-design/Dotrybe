<?php
// Ensure only JSON output
ini_set('display_errors', 0);
error_reporting(0);
header('Content-Type: application/json');
ob_start();
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $user_id = $data['user_id'] ?? null;

    if (!$user_id) {
        while (ob_get_level() > 0) { ob_end_clean(); }
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'user_id is required']);
        exit;
    }

    try {
        $conn = connectDB();
        $uid = (int)$user_id;
        
        // Delete related records first (foreign key constraints)
        $stmt1 = $conn->prepare("DELETE FROM bookings WHERE user_id = ?");
        $stmt1->bind_param("i", $uid);
        $stmt1->execute();
        $stmt1->close();

        $stmt2 = $conn->prepare("DELETE FROM contact_requests WHERE user_id = ?");
        $stmt2->bind_param("i", $uid);
        $stmt2->execute();
        $stmt2->close();

        $stmt3 = $conn->prepare("DELETE FROM notifications WHERE user_id = ?");
        $stmt3->bind_param("i", $uid);
        $stmt3->execute();
        $stmt3->close();
        
        // Delete user
        $stmt = $conn->prepare("DELETE FROM users WHERE id = ?");
        $stmt->bind_param("i", $uid);
        
        if ($stmt->execute()) {
            while (ob_get_level() > 0) { ob_end_clean(); }
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => 'User deleted successfully'
            ]);
        } else {
            while (ob_get_level() > 0) { ob_end_clean(); }
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Delete failed']);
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
