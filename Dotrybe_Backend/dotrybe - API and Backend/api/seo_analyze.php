<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

// Read input
$input = json_decode(file_get_contents("php://input"), true);

if (!isset($input['url']) || empty($input['url'])) {
    http_response_code(400);
    echo json_encode([
        "status" => false,
        "message" => "Website URL required",
        "seo_score" => "NA",
        "summary" => "No URL provided"
    ]);
    exit;
}

$url = trim($input['url']);

// Validate URL format
if (!filter_var($url, FILTER_VALIDATE_URL) && !preg_match('/^[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}/', $url)) {
    // If not a valid URL, try to add http://
    if (!preg_match('|^https?://|', $url)) {
        $url = 'http://' . $url;
    }
}

// Python FastAPI endpoint
$pythonApi = "http://10.38.158.53:8000/seo-analyze";

// Prepare payload
$payload = json_encode([
    "url" => $url
]);

$ch = curl_init($pythonApi);
curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_TIMEOUT, 120);
curl_setopt($ch, CURLOPT_CONNECTTIMEOUT, 10);
curl_setopt($ch, CURLOPT_HTTPHEADER, [
    "Content-Type: application/json"
]);
curl_setopt($ch, CURLOPT_POSTFIELDS, $payload);

// For debugging - disable SSL verification if needed (development only)
curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);
curl_setopt($ch, CURLOPT_SSL_VERIFYHOST, 0);

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
$curlError = curl_error($ch);
curl_close($ch);

// Check for curl errors
if ($response === false || !empty($curlError)) {
    http_response_code(503);
    echo json_encode([
        "status" => false,
        "message" => "AI server connection failed: " . ($curlError ?: "Unknown error"),
        "seo_score" => "NA",
        "summary" => "No analysis available"
    ]);
    exit;
}

// Check HTTP response code
if ($httpCode !== 200) {
    http_response_code($httpCode);
    echo json_encode([
        "status" => false,
        "message" => "AI server returned error (HTTP $httpCode)",
        "seo_score" => "NA",
        "summary" => "No analysis available"
    ]);
    exit;
}

// Try to decode response
$decodedResponse = json_decode($response, true);

// If response is valid JSON, ensure required fields exist
if (is_array($decodedResponse)) {
    // Add default fields if missing
    if (!isset($decodedResponse['seo_score'])) {
        $decodedResponse['seo_score'] = "NA";
    }
    if (!isset($decodedResponse['summary'])) {
        $decodedResponse['summary'] = "No analysis available";
    }
    http_response_code(200);
    echo json_encode($decodedResponse);
} else {
    // Response is not valid JSON, return error
    http_response_code(500);
    echo json_encode([
        "status" => false,
        "message" => "Invalid response from AI server",
        "seo_score" => "NA",
        "summary" => "No analysis available",
        "debug_response" => substr($response, 0, 500) // First 500 chars for debugging
    ]);
}
