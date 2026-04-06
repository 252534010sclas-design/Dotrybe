<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST' || $method === 'GET') {
    $category = $_REQUEST['category'] ?? null;
    $page = $_REQUEST['page'] ?? 1;
    $limit = $_REQUEST['limit'] ?? 10;
    $offset = ($page - 1) * $limit;

    try {
        $conn = connectDB();
        
        $query = "SELECT id, name, description, category, image_url, is_active, created_at FROM ai_tools";
        $countQuery = "SELECT COUNT(*) as count FROM ai_tools";

        if ($category) {
            $query .= " WHERE category = ?";
            $countQuery .= " WHERE category = ?";
        }

        $query .= " ORDER BY created_at DESC LIMIT ? OFFSET ?";

        // Get total count
        if ($category) {
            $countStmt = $conn->prepare($countQuery);
            $countStmt->bind_param("s", $category);
        } else {
            $countStmt = $conn->prepare($countQuery);
        }
        $countStmt->execute();
        $totalCount = $countStmt->get_result()->fetch_assoc()['count'];

        // Get tools
        $stmt = $conn->prepare($query);
        if ($category) {
            $stmt->bind_param("sii", $category, $limit, $offset);
        } else {
            $stmt->bind_param("ii", $limit, $offset);
        }
        $stmt->execute();
        $result = $stmt->get_result();
        $tools = $result->fetch_all(MYSQLI_ASSOC);

        http_response_code(200);
        echo json_encode([
            'status' => 'success',
            'data' => $tools,
            'pagination' => [
                'total' => $totalCount,
                'page' => $page,
                'limit' => $limit,
                'total_pages' => ceil($totalCount / $limit)
            ]
        ]);

        $stmt->close();
        $countStmt->close();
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
