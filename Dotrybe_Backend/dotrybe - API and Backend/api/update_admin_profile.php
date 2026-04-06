<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    
    $admin_id = $data['admin_id'] ?? null;
    $name = $data['name'] ?? null;
    $email = $data['email'] ?? null;
    $password = $data['password'] ?? null;

    if (!$admin_id) {
        http_response_code(400);
        echo json_encode(['status' => 'error', 'message' => 'admin_id is required']);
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
        if ($email) {
            $updateFields[] = "email = ?";
            $params[] = $email;
            $types .= 's';
        }
        if ($password) {
            $hashedPassword = password_hash($password, PASSWORD_BCRYPT);
            $updateFields[] = "password = ?";
            $params[] = $hashedPassword;
            $types .= 's';
        }

        if (empty($updateFields)) {
            http_response_code(400);
            echo json_encode(['status' => 'error', 'message' => 'No fields to update']);
            exit;
        }

        $params[] = $admin_id;
        $types .= 'i';

        $query = "UPDATE admins SET " . implode(", ", $updateFields) . " WHERE id = ?";
        $stmt = $conn->prepare($query);
        $stmt->bind_param($types, ...$params);
        
        if ($stmt->execute()) {
            http_response_code(200);
            echo json_encode([
                'status' => 'success',
                'message' => 'Admin profile updated successfully'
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
