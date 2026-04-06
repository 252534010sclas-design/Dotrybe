<?php
$host = "localhost";
$user = "dotrybe";
$pass = "Dotrybe@07";
$db   = "dotrybe";

// Do not emit PHP warnings to output - APIs must return JSON only
ini_set('display_errors', 0);
error_reporting(0);

function connectDB() {
    global $host, $user, $pass, $db;
    $conn = new mysqli($host, $user, $pass, $db);

    if ($conn->connect_error) {
        // Throw exception so caller can handle and return proper JSON
        throw new Exception("Database connection failed: " . $conn->connect_error);
    }

    return $conn;
}

// Note: do NOT create a connection at include time. Call connectDB() from API handlers.
// For backward compatibility with older API files that expect $conn to exist
// at include-time, create a global $conn here as well. This restores the
// previous behavior so existing endpoints continue to work.
try {
    $conn = new mysqli($host, $user, $pass, $db);
    // do not throw here; legacy callers expect $conn variable
} catch (Exception $e) {
    // ignore - connectDB() callers will throw if they need to
}
?>
