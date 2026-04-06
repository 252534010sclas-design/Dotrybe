<?php
header('Content-Type: application/json');
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'GET' || $method === 'POST') {
    if ($method === 'GET') {
        $status = $_GET['status'] ?? null;
        $search = $_GET['search'] ?? null;
        $page = $_GET['page'] ?? 1;
        $limit = $_GET['limit'] ?? 10;
    } else {
        $data = json_decode(file_get_contents("php://input"), true);
        $status = $data['status'] ?? null;
        $search = $data['search'] ?? null;
        $page = $data['page'] ?? 1;
        $limit = $data['limit'] ?? 10;
    }
    $offset = ($page - 1) * $limit;

    try {
        $conn = connectDB();
        
        // Fixed query with proper JOINs
        $query = "SELECT b.id, u.name as user_name, s.name as service_name, b.booking_date, b.status 
                  FROM bookings b 
                  JOIN users u ON b.user_id = u.id 
                  JOIN services s ON b.service_id = s.id";
        
        $countQuery = "SELECT COUNT(*) as count FROM bookings b 
                      JOIN users u ON b.user_id = u.id 
                      JOIN services s ON b.service_id = s.id";

        $conditions = [];
        $params = [];
        $types = '';

        if ($status) {
            $conditions[] = "b.status = ?";
            $params[] = $status;
            $types .= 's';
        }

        if ($search) {
            $searchTerm = "%$search%";
            $conditions[] = "(u.name LIKE ? OR s.name LIKE ? OR u.email LIKE ?)";
            $params[] = $searchTerm;
            $params[] = $searchTerm;
            $params[] = $searchTerm;
            $types .= 'sss';
        }

        if (!empty($conditions)) {
            $whereClause = " WHERE " . implode(" AND ", $conditions);
            $query .= $whereClause;
            $countQuery .= $whereClause;
        }

        $query .= " ORDER BY b.booking_date DESC LIMIT ? OFFSET ?";

        // Get total count
        if (!empty($params)) {
            $countStmt = $conn->prepare($countQuery);
            $countStmt->bind_param($types, ...$params);
        } else {
            $countStmt = $conn->prepare($countQuery);
        }
        $countStmt->execute();
        $totalCount = $countStmt->get_result()->fetch_assoc()['count'];

        // Get bookings
        $params[] = $limit;
        $params[] = $offset;
        $types .= 'ii';

        $stmt = $conn->prepare($query);
        if (!empty($params)) {
            $stmt->bind_param($types, ...$params);
        }
        $stmt->execute();
        $result = $stmt->get_result();
        $bookings = $result->fetch_all(MYSQLI_ASSOC);

        http_response_code(200);
        echo json_encode([
            'status' => 'success',
            'data' => $bookings,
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
