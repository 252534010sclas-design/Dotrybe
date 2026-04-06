<?php
// Ensure only JSON output
ini_set('display_errors', 0);
error_reporting(0);
header('Content-Type: application/json');
// start output buffering to prevent stray output
ob_start();
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $user_id = $data['user_id'] ?? null;
    $is_blocked = isset($data['is_blocked']) ? $data['is_blocked'] : true;

    if (!$user_id) {
        while (ob_get_level() > 0) { ob_end_clean(); }
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'user_id is required']);
        exit;
    }

    try {
        $conn = connectDB();

        $uid = (int)$user_id;
        $status = $is_blocked ? 'blocked' : 'active';
        $stmt = $conn->prepare("UPDATE users SET status = ? WHERE id = ?");
        $stmt->bind_param("si", $status, $uid);

        if ($stmt->execute()) {
            while (ob_get_level() > 0) { ob_end_clean(); }
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => $is_blocked ? 'User blocked successfully' : 'User unblocked successfully'
            ]);
        } else {
            while (ob_get_level() > 0) { ob_end_clean(); }
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Update failed']);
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
