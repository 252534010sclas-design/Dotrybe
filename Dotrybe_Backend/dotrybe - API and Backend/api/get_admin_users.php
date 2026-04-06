<?php
// Ensure the script outputs only JSON. Suppress PHP warnings/notices that may emit HTML
ini_set('display_errors', 0);
error_reporting(0);
header('Content-Type: application/json');
require_once 'db.php';
// Start output buffering so any accidental output can be cleared before sending JSON
ob_start();

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'POST') {
    $data = json_decode(file_get_contents("php://input"), true);
    $search = $data['search'] ?? null;
    $page = isset($data['page']) ? (int)$data['page'] : 1;
    $limit = isset($data['limit']) ? (int)$data['limit'] : 10;
    $offset = ($page - 1) * $limit;

    try {
        $conn = connectDB();
        
        // Include total_bookings per user to show counts in admin UI.
        // Note: some installations may not have `phone` or `status` columns; select empty
        // defaults so the query works across schemas.
        $query = "SELECT id, name, email, '' AS phone, '' AS status, created_at,
              (SELECT COUNT(*) FROM bookings b WHERE b.user_id = users.id) as total_bookings
              FROM users";
        $countQuery = "SELECT COUNT(*) as count FROM users";

        if ($search) {
            $searchTerm = "%$search%";
            // Only search name and email (phone may not exist in some schemas)
            $query .= " WHERE name LIKE ? OR email LIKE ?";
            $countQuery .= " WHERE name LIKE ? OR email LIKE ?";
        }

        $query .= " ORDER BY created_at DESC LIMIT ? OFFSET ?";

        // Get total count
        if ($search) {
            $countStmt = $conn->prepare($countQuery);
            if ($countStmt === false) throw new Exception('DB prepare failed: ' . $conn->error);
            $countStmt->bind_param("ss", $searchTerm, $searchTerm);
        } else {
            $countStmt = $conn->prepare($countQuery);
            if ($countStmt === false) throw new Exception('DB prepare failed: ' . $conn->error);
        }
        if (!$countStmt->execute()) throw new Exception('DB execute failed: ' . $countStmt->error);
        $countRes = $countStmt->get_result();
        $totalCount = $countRes ? $countRes->fetch_assoc()['count'] : 0;

        // Get users
        $stmt = $conn->prepare($query);
        if ($stmt === false) throw new Exception('DB prepare failed: ' . $conn->error);
        if ($search) {
            if (!$stmt->bind_param("ssii", $searchTerm, $searchTerm, $limit, $offset)) {
                throw new Exception('DB bind_param failed: ' . $stmt->error);
            }
        } else {
            if (!$stmt->bind_param("ii", $limit, $offset)) {
                throw new Exception('DB bind_param failed: ' . $stmt->error);
            }
        }
        if (!$stmt->execute()) throw new Exception('DB execute failed: ' . $stmt->error);
        $result = $stmt->get_result();
        $users = $result ? $result->fetch_all(MYSQLI_ASSOC) : [];

        // Clear any buffered output (such as warnings/HTML) so the client receives only JSON
        while (ob_get_level() > 0) { ob_end_clean(); }
        http_response_code(200);
        echo json_encode([
            'status' => 'success',
            'data' => $users,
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
