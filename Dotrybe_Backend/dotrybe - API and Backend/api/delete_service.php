<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $service_id = $data['service_id'] ?? null;

    if (!$service_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'service_id is required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        // Get image URL to delete
        $imageResult = $conn->query("SELECT image_url FROM services WHERE id = $service_id");
        if ($imageRow = $imageResult->fetch_assoc()) {
            if (file_exists($imageRow['image_url'])) {
                unlink($imageRow['image_url']);
            }
        }

        // Delete related bookings
        $conn->query("DELETE FROM bookings WHERE service_id = $service_id");
        
        // Delete service
        $stmt = $conn->prepare("DELETE FROM services WHERE id = ?");
        $stmt->bind_param("i", $service_id);
        
        if ($stmt->execute()) {
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => 'Service deleted successfully'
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
