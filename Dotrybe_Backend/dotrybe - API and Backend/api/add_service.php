<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    // Support both form-data and application/json requests
    $contentType = $_SERVER['CONTENT_TYPE'] ?? '';
    $title = null;
    $description = null;
    $price = null;
    $duration = null;
    $image = $_FILES['image'] ?? null;

    if (strpos($contentType, 'application/json') !== false) {
        $data = json_decode(file_get_contents('php://input'), true);
        $title = $data['title'] ?? null;
        $description = $data['description'] ?? null;
        $price = $data['price'] ?? null;
        $duration = $data['duration'] ?? null;
        // no file upload possible via JSON, image will be generated server-side
        $image = null;
    } else {
        $title = $_POST['title'] ?? null;
        $description = $_POST['description'] ?? null;
        $price = $_POST['price'] ?? null;
        $duration = $_POST['duration'] ?? null;
        $image = $_FILES['image'] ?? null;
    }

    // title and description are required; price may be zero
    if (!$title || !$description) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'title and description are required']);
        exit;
    }

    // normalize optional fields
    $price = isset($price) ? (float)$price : 0.0;
    $duration = $duration ?? '';

    try {
        $conn = connectDB();
        
        $imagePath = null;
        if ($image && isset($image['error']) && $image['error'] === UPLOAD_ERR_OK) {
            $uploadDir = '../uploads/services/';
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

        // If there is no uploaded image, generate a simple placeholder URL based on the title
        if (empty($imagePath)) {
            $encoded = urlencode($title);
            $imagePath = "https://via.placeholder.com/400x200.png?text={$encoded}";
        }

        // Insert into actual schema: name, description, image_url, status
        $stmt = $conn->prepare("INSERT INTO services (name, description, image_url, status, created_at) VALUES (?, ?, ?, 'active', NOW())");
        $stmt->bind_param("sss", $title, $description, $imagePath);

        if ($stmt->execute()) {
            $serviceId = $conn->insert_id;
            // fetch inserted row to return
            $res = $conn->query("SELECT id, name AS title, description, image_url FROM services WHERE id = " . intval($serviceId));
            $row = $res ? $res->fetch_assoc() : null;
            http_response_code(201);
            $resp = ['status' => 'success', 'message' => 'Service added successfully', 'service_id' => $serviceId];
            if ($row) $resp['service'] = $row;
            echo json_encode($resp);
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
