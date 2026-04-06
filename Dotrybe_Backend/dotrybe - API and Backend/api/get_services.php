<?php
header("Content-Type: application/json");
require "db.php";

$result = $conn->query(
    "SELECT id, name, description, image_url 
     FROM services WHERE status='active'"
);

$services = [];

while ($row = $result->fetch_assoc()) {
    // If image_url is empty or missing, provide a simple placeholder image URL
    if (empty($row['image_url'])) {
        $name = strtolower($row['name'] ?? '');
        if (strpos($name, 'seo') !== false || strpos($name, 'optimization') !== false) {
            $row['image_url'] = 'https://dutchuncles.in/wp-content/uploads/2020/12/VCG-7th-Featured-Image-2.jpg';
        } else if (strpos($name, 'social') !== false || strpos($name, 'media') !== false) {
            $row['image_url'] = 'https://www.repindia.com/wp-content/uploads/2022/06/Social-Media-Marketing.jpg';
        } else if (strpos($name, 'google') !== false || strpos($name, 'ads') !== false) {
            $row['image_url'] = 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQlMau98IT6bvNpmIstbng9EbqiS6V5uw94bw&s';
        } else {
            $row['image_url'] = 'https://via.placeholder.com/400x200.png?text=' . urlencode($row['name'] ?? 'Service');
        }
    }
    $row['name'] = $row['name'] ?? $row['title'] ?? '';
    $services[] = $row;
}

echo json_encode([
    "status" => true,
    "services" => $services
]);
