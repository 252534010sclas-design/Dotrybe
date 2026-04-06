<?php
// Ensure JSON-only output with proper error handling
ini_set('display_errors', 0);
error_reporting(0);
header('Content-Type: application/json');
ob_start();
require_once 'db.php';

$method = $_SERVER['REQUEST_METHOD'];

if ($method === 'GET' || $method === 'POST') {
    try {
        $conn = connectDB();
        
        // Get total users
        $usersResult = $conn->query("SELECT COUNT(*) as count FROM users");
        $totalUsers = $usersResult ? $usersResult->fetch_assoc()['count'] : 0;

        // Get total services
        $servicesResult = $conn->query("SELECT COUNT(*) as count FROM services");
        $totalServices = $servicesResult ? $servicesResult->fetch_assoc()['count'] : 0;

        // Get total bookings
        $bookingsResult = $conn->query("SELECT COUNT(*) as count FROM bookings");
        $totalBookings = $bookingsResult ? $bookingsResult->fetch_assoc()['count'] : 0;

        // Get pending contact requests
        $contactResult = $conn->query("SELECT COUNT(*) as count FROM contact_requests WHERE status = 'pending'");
        $pendingContacts = $contactResult ? $contactResult->fetch_assoc()['count'] : 0;

        // Get recent bookings with user and service names via JOIN
        $recentBookingsQuery = "SELECT b.id, s.name as service_name, u.name as user_name, b.booking_date 
                                FROM bookings b 
                                JOIN users u ON b.user_id = u.id 
                                JOIN services s ON b.service_id = s.id 
                                ORDER BY b.booking_date DESC LIMIT 5";
        $recentBookingsResult = $conn->query($recentBookingsQuery);
        $recentBookings = $recentBookingsResult ? $recentBookingsResult->fetch_all(MYSQLI_ASSOC) : [];

        while (ob_get_level() > 0) { ob_end_clean(); }
        http_response_code(200);
        echo json_encode([
            'status' => 'success',
            'data' => [
                'total_users' => $totalUsers,
                'total_services' => $totalServices,
                'total_bookings' => $totalBookings,
                'pending_contacts' => $pendingContacts,
                'recent_bookings' => $recentBookings
            ]
        ]);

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
