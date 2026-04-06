<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $admin_id = $data['admin_id'] ?? null;

    if (!$admin_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'admin_id is required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        $stmt = $conn->prepare("SELECT id, username, email, name, role, created_at FROM admins WHERE id = ?");
        $stmt->bind_param("i", $admin_id);
        $stmt->execute();
        $result = $stmt->get_result();

        if ($result->num_rows > 0) {
            $admin = $result->fetch_assoc();
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'data' => $admin
            ]);
        } else {
            http_response_code(404);
            echo json_encode(['status' => 'error', 'message' => 'Admin not found']);
        }
        
        $stmt->close();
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
