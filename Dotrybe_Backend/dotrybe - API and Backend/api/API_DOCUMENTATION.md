# Dotrybe API Documentation

## Complete API Reference with JSON Examples

---

## 📋 USER PROFILE APIs

### 1. Get User Profile
**Endpoint:** `get_user_profile.php`  
**Method:** POST

#### Request:
```json
{
  "user_id": 1
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "phone": "+1234567890",
    "address": "123 Main St, City",
    "profile_picture": "path/to/image.jpg",
    "created_at": "2024-01-15 10:30:00"
  }
}
```

#### Error Response (400):
```json
{
  "status": "error",
  "message": "user_id is required"
}
```

---

### 2. Update User Profile
**Endpoint:** `update_user_profile.php`  
**Method:** POST

#### Request:
```json
{
  "user_id": 1,
  "name": "John Updated",
  "email": "newemail@example.com",
  "phone": "+9876543210",
  "address": "456 Oak Ave, City"
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "Profile updated successfully"
}
```

---

## 📋 ADMIN PROFILE APIs

### 3. Get Admin Profile
**Endpoint:** `get_admin_profile.php`  
**Method:** POST

#### Request:
```json
{
  "admin_id": 1
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "data": {
    "id": 1,
    "username": "admin1",
    "email": "admin@example.com",
    "name": "Admin User",
    "role": "super_admin",
    "created_at": "2024-01-01 00:00:00"
  }
}
```

---

### 4. Update Admin Profile
**Endpoint:** `update_admin_profile.php`  
**Method:** POST

#### Request:
```json
{
  "admin_id": 1,
  "name": "Updated Admin",
  "email": "newemail@admin.com",
  "password": "newpassword123"
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "Admin profile updated successfully"
}
```

---

## 📊 ADMIN DASHBOARD APIs

### 5. Get Admin Dashboard Stats
**Endpoint:** `get_admin_dashboard_stats.php`  
**Method:** POST

#### Request:
```json
{}
```

#### Success Response (200):
```json
{
  "status": "success",
  "data": {
    "total_users": 245,
    "total_services": 18,
    "total_bookings": 1203,
    "pending_contacts": 5,
    "recent_bookings": [
      {
        "id": 100,
        "service_name": "SEO Optimization",
        "user_name": "John Doe",
        "booking_date": "2024-01-20 14:30:00",
        "status": "confirmed"
      },
      {
        "id": 99,
        "service_name": "Content Writing",
        "user_name": "Jane Smith",
        "booking_date": "2024-01-20 10:15:00",
        "status": "pending"
      }
    ]
  }
}
```

---

## 👥 USER MANAGEMENT APIs

### 6. Get All Admin Users (Paginated)
**Endpoint:** `get_admin_users.php`  
**Method:** POST

#### Request:
```json
{
  "search": "john",
  "page": 1,
  "limit": 10
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "phone": "+1234567890",
      "status": "active",
      "created_at": "2024-01-15 10:30:00"
    },
    {
      "id": 2,
      "name": "Johnny Smith",
      "email": "johnny@example.com",
      "phone": "+9876543210",
      "status": "active",
      "created_at": "2024-01-16 11:45:00"
    }
  ],
  "pagination": {
    "total": 15,
    "page": 1,
    "limit": 10,
    "total_pages": 2
  }
}
```

---

### 7. Block/Unblock User
**Endpoint:** `block_user.php`  
**Method:** POST

#### Request (Block):
```json
{
  "user_id": 5,
  "is_blocked": true
}
```

#### Request (Unblock):
```json
{
  "user_id": 5,
  "is_blocked": false
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "User blocked successfully"
}
```

---

### 8. Delete User
**Endpoint:** `delete_user.php`  
**Method:** POST

#### Request:
```json
{
  "user_id": 5
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "User deleted successfully"
}
```

---

## 🛠️ SERVICE MANAGEMENT APIs

### 9. Add Service
**Endpoint:** `add_service.php`  
**Method:** POST (FormData)

#### Request:
```
form-data:
  - title: "SEO Optimization"
  - description: "Complete SEO service for your website"
  - price: "199.99"
  - duration: "30 days"
  - image: <file>
```

#### Success Response (201):
```json
{
  "status": "success",
  "message": "Service added successfully",
  "service_id": 45
}
```

---

### 10. Update Service
**Endpoint:** `update_service.php`  
**Method:** POST (FormData)

#### Request:
```
form-data:
  - service_id: "45"
  - title: "Advanced SEO"
  - description: "Premium SEO service"
  - price: "299.99"
  - duration: "60 days"
  - image: <file> (optional)
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "Service updated successfully"
}
```

---

### 11. Delete Service
**Endpoint:** `delete_service.php`  
**Method:** POST

#### Request:
```json
{
  "service_id": 45
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "Service deleted successfully"
}
```

---

## 📅 BOOKING MANAGEMENT APIs

### 12. Get All Bookings (Admin View)
**Endpoint:** `get_all_bookings.php`  
**Method:** POST

#### Request:
```json
{
  "status": "pending",
  "search": "john",
  "page": 1,
  "limit": 20
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "data": [
    {
      "id": 100,
      "booking_id": "BK001",
      "service_name": "SEO Optimization",
      "user_name": "John Doe",
      "user_email": "john@example.com",
      "booking_date": "2024-01-20 14:30:00",
      "status": "pending",
      "price": "199.99"
    }
  ],
  "pagination": {
    "total": 5,
    "page": 1,
    "limit": 20,
    "total_pages": 1
  }
}
```

---

### 13. Update Booking Status
**Endpoint:** `update_booking_status.php`  
**Method:** POST

#### Request:
```json
{
  "booking_id": 100,
  "status": "confirmed"
}
```

Valid statuses: `pending`, `confirmed`, `completed`, `cancelled`

#### Success Response (200):
```json
{
  "status": "success",
  "message": "Booking status updated successfully"
}
```

---

### 14. Cancel Booking
**Endpoint:** `cancel_booking.php`  
**Method:** POST

#### Request:
```json
{
  "booking_id": 100,
  "user_id": 5
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "Booking cancelled successfully"
}
```

---

## 📱 USER DASHBOARD API

### 15. Get User Dashboard
**Endpoint:** `get_user_dashboard.php`  
**Method:** POST

#### Request:
```json
{
  "user_id": 1
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "data": {
    "user": {
      "name": "John Doe",
      "email": "john@example.com",
      "phone": "+1234567890"
    },
    "total_bookings": 5,
    "pending_notifications": 3,
    "recent_bookings": [
      {
        "id": 100,
        "booking_id": "BK001",
        "service_name": "SEO Optimization",
        "booking_date": "2024-01-20 14:30:00",
        "status": "confirmed",
        "price": "199.99"
      }
    ]
  }
}
```

---

## 🤖 AI TOOLS APIs

### 16. Get AI Tools
**Endpoint:** `get_ai_tools.php`  
**Method:** GET/POST

#### Request:
```json
{
  "category": "content",
  "page": 1,
  "limit": 10
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "name": "Content Generator",
      "description": "Generate unique content automatically",
      "category": "content",
      "image_url": "path/to/image.jpg",
      "is_active": 1,
      "created_at": "2024-01-15 10:30:00"
    }
  ],
  "pagination": {
    "total": 8,
    "page": 1,
    "limit": 10,
    "total_pages": 1
  }
}
```

---

### 17. Add AI Tool
**Endpoint:** `add_ai_tool.php`  
**Method:** POST (FormData)

#### Request:
```
form-data:
  - name: "SEO Analyzer"
  - description: "Advanced SEO analysis tool"
  - category: "seo"
  - is_active: 1
  - image: <file>
```

#### Success Response (201):
```json
{
  "status": "success",
  "message": "AI Tool added successfully",
  "tool_id": 8
}
```

---

### 18. Update AI Tool
**Endpoint:** `update_ai_tool.php`  
**Method:** POST (FormData)

#### Request:
```
form-data:
  - tool_id: "8"
  - name: "Advanced SEO Analyzer"
  - description: "Premium SEO analysis"
  - category: "seo"
  - is_active: 1
  - image: <file> (optional)
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "AI Tool updated successfully"
}
```

---

### 19. Delete AI Tool
**Endpoint:** `delete_ai_tool.php`  
**Method:** POST

#### Request:
```json
{
  "tool_id": 8
}
```

#### Success Response (200):
```json
{
  "status": "success",
  "message": "AI Tool deleted successfully"
}
```

---

## Common Error Responses

### 400 Bad Request
```json
{
  "status": "error",
  "message": "Required field is missing"
}
```

### 404 Not Found
```json
{
  "status": "error",
  "message": "Resource not found"
}
```

### 405 Method Not Allowed
```json
{
  "status": "error",
  "message": "Method not allowed"
}
```

### 500 Server Error
```json
{
  "status": "error",
  "message": "Internal server error message"
}
```

---

## 📝 Summary

| # | API | Endpoint | Method | Status |
|---|-----|----------|--------|--------|
| 1 | Get User Profile | `get_user_profile.php` | POST | ✅ |
| 2 | Update User Profile | `update_user_profile.php` | POST | ✅ |
| 3 | Get Admin Profile | `get_admin_profile.php` | POST | ✅ |
| 4 | Update Admin Profile | `update_admin_profile.php` | POST | ✅ |
| 5 | Get Admin Dashboard Stats | `get_admin_dashboard_stats.php` | POST | ✅ |
| 6 | Get Admin Users | `get_admin_users.php` | POST | ✅ |
| 7 | Block/Unblock User | `block_user.php` | POST | ✅ |
| 8 | Delete User | `delete_user.php` | POST | ✅ |
| 9 | Add Service | `add_service.php` | POST | ✅ |
| 10 | Update Service | `update_service.php` | POST | ✅ |
| 11 | Delete Service | `delete_service.php` | POST | ✅ |
| 12 | Get All Bookings | `get_all_bookings.php` | POST | ✅ |
| 13 | Update Booking Status | `update_booking_status.php` | POST | ✅ |
| 14 | Cancel Booking | `cancel_booking.php` | POST | ✅ |
| 15 | Get User Dashboard | `get_user_dashboard.php` | POST | ✅ |
| 16 | Get AI Tools | `get_ai_tools.php` | GET/POST | ✅ |
| 17 | Add AI Tool | `add_ai_tool.php` | POST | ✅ |
| 18 | Update AI Tool | `update_ai_tool.php` | POST | ✅ |
| 19 | Delete AI Tool | `delete_ai_tool.php` | POST | ✅ |

---

## 🗂️ Database Tables Required

Ensure these tables exist in your database:

```sql
-- Already existing (keep as is)
users
admins
services
bookings
contact_requests
notifications

-- New table needed for AI Tools
CREATE TABLE ai_tools (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  category VARCHAR(100),
  image_url VARCHAR(255),
  is_active BOOLEAN DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

All APIs are now ready to use! 🚀
