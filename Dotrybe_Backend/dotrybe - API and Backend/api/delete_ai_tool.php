<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $tool_id = $data['tool_id'] ?? null;

    if (!$tool_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'tool_id is required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        // Get image URL
        $imageResult = $conn->query("SELECT image_url FROM ai_tools WHERE id = $tool_id");
        if ($imageRow = $imageResult->fetch_assoc()) {
            if (file_exists($imageRow['image_url'])) {
                unlink($imageRow['image_url']);
            }
        }

        // Delete tool
        $stmt = $conn->prepare("DELETE FROM ai_tools WHERE id = ?");
        $stmt->bind_param("i", $tool_id);
        
        if ($stmt->execute()) {
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => 'AI Tool deleted successfully'
            ]);
        } else {
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Delete failed']);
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
