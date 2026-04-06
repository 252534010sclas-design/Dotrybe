<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $name = $_POST['name'] ?? null;
    $description = $_POST['description'] ?? null;
    $category = $_POST['category'] ?? null;
    $is_active = $_POST['is_active'] ?? 1;
    $image = $_FILES['image'] ?? null;

    if (!$name || !$description || !$category) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'name, description, and category are required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        $imagePath = null;
        if ($image && $image['error'] === UPLOAD_ERR_OK) {
            $uploadDir = '../uploads/ai_tools/';
            if (!is_dir($uploadDir)) {
                mkdir($uploadDir, 0777, true);
            }
            
            $filename = uniqid() . '_' . basename($image['name']);
            $imagePath = $uploadDir . $filename;
            
            if (!move_uploaded_file($image['tmp_name'], $imagePath)) {
                http_response_code(500);
                echo json_encode(['status' => 'error', 'message' => 'Failed to upload image']);
                exit;
            }
        }

        $stmt = $conn->prepare("INSERT INTO ai_tools (name, description, category, image_url, is_active, created_at) VALUES (?, ?, ?, ?, ?, NOW())");
        $stmt->bind_param("ssssi", $name, $description, $category, $imagePath, $is_active);
        
        if ($stmt->execute()) {
            $toolId = $conn->insert_id;
            http_response_code(201);
            echo json_encode([
                'status' => 'success',
                'message' => 'AI Tool added successfully',
                'tool_id' => $toolId
            ]);
        } else {
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Insert failed']);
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
