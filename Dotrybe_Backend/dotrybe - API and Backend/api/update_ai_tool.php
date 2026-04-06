<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $tool_id = $_POST['tool_id'] ?? null;
    $name = $_POST['name'] ?? null;
    $description = $_POST['description'] ?? null;
    $category = $_POST['category'] ?? null;
    $is_active = $_POST['is_active'] ?? null;
    $image = $_FILES['image'] ?? null;

    if (!$tool_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'tool_id is required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        $updateFields = [];
        $params = [];
        $types = '';

        if ($name) {
            $updateFields[] = "name = ?";
            $params[] = $name;
            $types .= 's';
        }
        if ($description) {
            $updateFields[] = "description = ?";
            $params[] = $description;
            $types .= 's';
        }
        if ($category) {
            $updateFields[] = "category = ?";
            $params[] = $category;
            $types .= 's';
        }
        if ($is_active !== null) {
            $updateFields[] = "is_active = ?";
            $params[] = $is_active;
            $types .= 'i';
        }

        if ($image && $image['error'] === UPLOAD_ERR_OK) {
            $uploadDir = '../uploads/ai_tools/';
            if (!is_dir($uploadDir)) {
                mkdir($uploadDir, 0777, true);
            }
            
            $filename = uniqid() . '_' . basename($image['name']);
            $imagePath = $uploadDir . $filename;
            
            if (move_uploaded_file($image['tmp_name'], $imagePath)) {
                // Delete old image
                $oldImageResult = $conn->query("SELECT image_url FROM ai_tools WHERE id = $tool_id");
                if ($oldImage = $oldImageResult->fetch_assoc()) {
                    if (file_exists($oldImage['image_url'])) {
                        unlink($oldImage['image_url']);
                    }
                }
                
                $updateFields[] = "image_url = ?";
                $params[] = $imagePath;
                $types .= 's';
            }
        }

        if (empty($updateFields)) {
            http_response_code(400);
            echo json_encode(['status' => 'error', 'message' => 'No fields to update']);
            exit;
        }

        $params[] = $tool_id;
        $types .= 'i';

        $query = "UPDATE ai_tools SET " . implode(", ", $updateFields) . " WHERE id = ?";
        $stmt = $conn->prepare($query);
        $stmt->bind_param($types, ...$params);
        
        if ($stmt->execute()) {
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => 'AI Tool updated successfully'
            ]);
        } else {
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Update failed']);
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
