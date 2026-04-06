<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $contentType = $_SERVER['CONTENT_TYPE'] ?? '';
    $service_id = null;
    $title = null;
    $description = null;
    $price = null;
    $duration = null;
    $image = $_FILES['image'] ?? null;

    $isJson = strpos($contentType, 'application/json') !== false;
    if ($isJson) {
        $data = json_decode(file_get_contents('php://input'), true);
        $service_id = $data['service_id'] ?? null;
        $title = array_key_exists('title', $data) ? $data['title'] : null;
        $description = array_key_exists('description', $data) ? $data['description'] : null;
        $price = array_key_exists('price', $data) ? $data['price'] : null;
        $duration = array_key_exists('duration', $data) ? $data['duration'] : null;
    } else {
        $service_id = $_POST['service_id'] ?? null;
        $title = isset($_POST['title']) ? $_POST['title'] : null;
        $description = isset($_POST['description']) ? $_POST['description'] : null;
        $price = isset($_POST['price']) ? $_POST['price'] : null;
        $duration = isset($_POST['duration']) ? $_POST['duration'] : null;
        $image = $_FILES['image'] ?? null;
    }

    if (!$service_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'service_id is required']);
        exit;
    }

    try {
        $conn = connectDB();
        
        $updateFields = [];
        $params = [];
        $types = '';

        // Use 'name' column for service title in DB
        if ($isJson ? array_key_exists('title', $data) : isset($_POST['title'])) {
            $updateFields[] = "name = ?";
            $params[] = $title;
            $types .= 's';
        }
        if ($isJson ? array_key_exists('description', $data) : isset($_POST['description'])) {
            $updateFields[] = "description = ?";
            $params[] = $description;
            $types .= 's';
        }

        if ($image && $image['error'] === UPLOAD_ERR_OK) {
            $uploadDir = '../uploads/services/';
            if (!is_dir($uploadDir)) {
                mkdir($uploadDir, 0777, true);
            }
            
            $filename = uniqid() . '_' . basename($image['name']);
            $imagePath = $uploadDir . $filename;
            
            if (move_uploaded_file($image['tmp_name'], $imagePath)) {
                // Delete old image if exists
                $oldImageResult = $conn->query("SELECT image_url FROM services WHERE id = $service_id");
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
            // Nothing to update but still consider it success to avoid 400 when client only wants to update timestamp or similar
            http_response_code(200);
            echo json_encode(['status' => 'success', 'message' => 'No changes provided', 'service_id' => $service_id]);
            exit;
        }

        $params[] = $service_id;
        $types .= 'i';

        $query = "UPDATE services SET " . implode(", ", $updateFields) . " WHERE id = ?";
        $stmt = $conn->prepare($query);
        $stmt->bind_param($types, ...$params);
        
        if ($stmt->execute()) {
            // fetch updated row to return to client
            $res = $conn->query("SELECT id, name AS title, description, image_url FROM services WHERE id = " . intval($service_id));
            $row = $res ? $res->fetch_assoc() : null;
            http_response_code(200);
            $response = ['status' => 'success', 'message' => 'Service updated successfully', 'service_id' => $service_id];
            if ($row) {
                $response['service'] = $row;
            }
            echo json_encode($response);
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
