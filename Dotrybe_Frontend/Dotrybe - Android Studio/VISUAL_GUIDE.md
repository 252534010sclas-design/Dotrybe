# 🎯 Dotrybe Authentication - Visual Flow Guide

## User Journey Maps

### 1. New User Sign Up Journey
```
┌─────────────────────────────────────────────────────────────┐
│                     SIGN UP FLOW                             │
└─────────────────────────────────────────────────────────────┘

    MainActivity
         │
         └─► Click "Sign Up" 
             └──► SignUpActivity
                 │
                 ├─ Enter Name
                 ├─ Enter Email
                 ├─ Enter Password
                 │
                 └─► Click "Sign Up" Button
                     │
                     ├─ Validate:
                     │  ├─ All fields filled
                     │  └─ Password >= 6 chars
                     │
                     └─► HTTP POST to signup.php
                         │
                         ├─ API validates email not duplicate
                         ├─ Hash password
                         └─ INSERT INTO users table
                             │
                             ├─ Success: "User registered successfully"
                             │  └─► finish() → Return to MainActivity
                             │
                             └─ Error: "Email already registered"
                                └─► Show error, stay on form
```

### 2. Existing User Login Journey
```
┌─────────────────────────────────────────────────────────────┐
│                   USER LOGIN FLOW                            │
└─────────────────────────────────────────────────────────────┘

    MainActivity
         │
         ├─► "User Login" Tab Selected ✓ (default)
         │
         ├─ Enter Email
         ├─ Enter Password
         │
         └─► Click "Login" Button
             │
             ├─ Validate:
             │  └─ Both fields filled
             │
             └─► HTTP POST to user_login.php
                 │
                 ├─ Query: SELECT FROM users WHERE email = ?
                 ├─ Verify: password_verify(input, hashed)
                 │
                 ├─ Success:
                 │  ├─ Return user ID, name, email
                 │  ├─ Save to SharedPreferences:
                 │  │  ├─ is_logged_in = true
                 │  │  ├─ user_role = "user"
                 │  │  ├─ user_id = 1
                 │  │  ├─ user_name = "John Doe"
                 │  │  └─ user_email = "john@example.com"
                 │  │
                 │  └─► Navigate to UserDashboardActivity
                 │
                 └─ Error:
                    ├─ "User not found"
                    └─ "Invalid password"
                       └─► Show error toast, clear fields
```

### 3. Admin Login Journey
```
┌─────────────────────────────────────────────────────────────┐
│                   ADMIN LOGIN FLOW                           │
└─────────────────────────────────────────────────────────────┘

    MainActivity
         │
         ├─► Click "Admin Login" Tab
         │
         ├─ UI Changes:
         │  ├─ Hide: "Forgot Password?"
         │  ├─ Hide: "Sign Up" section
         │  └─ Show: Admin toggle switch
         │
         ├─ Enter Email
         ├─ Enter Password
         │
         └─► Click "Login" Button
             │
             ├─ Validate:
             │  └─ Both fields filled
             │
             └─► HTTP POST to admin_login.php
                 │
                 ├─ Query: SELECT FROM admins WHERE email = ?
                 ├─ Verify: password_verify(input, hashed)
                 │
                 ├─ Success:
                 │  ├─ Return role = "admin"
                 │  ├─ Save to SharedPreferences:
                 │  │  ├─ is_logged_in = true
                 │  │  ├─ user_role = "admin"
                 │  │  └─ user_email = "admin@example.com"
                 │  │
                 │  └─► Navigate to AdminDashboardActivity
                 │
                 └─ Error:
                    ├─ "Admin not found"
                    └─ "Invalid admin password"
                       └─► Show error toast, clear fields
```

### 4. Forgot Password Journey
```
┌─────────────────────────────────────────────────────────────┐
│              FORGOT PASSWORD FLOW                            │
└─────────────────────────────────────────────────────────────┘

    MainActivity
         │
         └─► Click "Forgot Password?" (User Tab only)
             │
             └──► ForgotPasswordActivity
                 │
                 ├─ Enter Email
                 ├─ Enter New Password
                 ├─ Confirm New Password
                 │
                 └─► Click "Send Reset" Button
                     │
                     ├─ Validate:
                     │  ├─ Email filled
                     │  ├─ New password filled
                     │  ├─ Confirm password filled
                     │  ├─ Passwords match
                     │  └─ Password >= 6 chars
                     │
                     └─► HTTP POST to forgot_password.php
                         │
                         ├─ Query: SELECT FROM users WHERE email = ?
                         │
                         ├─ Success:
                         │  ├─ Hash new password
                         │  ├─ UPDATE users SET password = ? WHERE email = ?
                         │  ├─ Show: "Password reset successful"
                         │  └─► finish() → Return to MainActivity
                         │      └─ User can now login with new password
                         │
                         └─ Error:
                            ├─ "User not found" (email doesn't exist)
                            └─ "Failed to reset password" (database error)
                               └─► Show error, user can retry
```

## Database Schema

```
┌─────────────────────────────────────────┐
│            USERS TABLE                  │
├─────────────────────────────────────────┤
│ id (INT, PK)                            │
│ name (VARCHAR 100)                      │
│ email (VARCHAR 150, UNIQUE)             │
│ password (VARCHAR 255, hashed)          │
│ created_at (TIMESTAMP)                  │
└─────────────────────────────────────────┘

EXAMPLE DATA:
┌────┬──────────────┬──────────────────────┬──────────────────┐
│ id │ name         │ email                │ password (hashed)│
├────┼──────────────┼──────────────────────┼──────────────────┤
│ 1  │ Karthik      │ karthik@gmail.com    │ $2y$10$DOE7p...  │
│ 2  │ Test User    │ testuser@example.com │ $2y$10$ABC1x...  │
└────┴──────────────┴──────────────────────┴──────────────────┘


┌─────────────────────────────────────────┐
│            ADMINS TABLE                 │
├─────────────────────────────────────────┤
│ id (INT, PK)                            │
│ email (VARCHAR 150, UNIQUE)             │
│ password (VARCHAR 255, hashed)          │
│ role (VARCHAR 50, DEFAULT 'admin')      │
│ created_at (TIMESTAMP)                  │
└─────────────────────────────────────────┘

EXAMPLE DATA:
┌────┬──────────────────────────────┬──────────────────┬───────┐
│ id │ email                        │ password (hashed)│ role  │
├────┼──────────────────────────────┼──────────────────┼───────┤
│ 1  │ dotrybedigitalagency@gmail.c │ $2y$10$q4c2h...  │ admin │
└────┴──────────────────────────────┴──────────────────┴───────┘
```

## Session Management

```
┌──────────────────────────────────────────────────────────┐
│           SHARED PREFERENCES (login_prefs)              │
├──────────────────────────────────────────────────────────┤
│                                                           │
│  KEY                  │  VALUE              │  TYPE     │
│  ──────────────────────────────────────────────────────  │
│  is_logged_in         │  true/false         │  boolean  │
│  user_role            │  "user" or "admin"  │  String   │
│  user_email           │  "user@example.com" │  String   │
│  user_id              │  1                  │  int      │
│  user_name            │  "John Doe"         │  String   │
│                                                           │
└──────────────────────────────────────────────────────────┘
```

## API Request/Response Examples

### Sign Up
```
REQUEST:
POST /dotrybe/api/signup.php HTTP/1.1
Host: 10.0.2.2
Content-Type: application/json

{
  "name": "New User",
  "email": "newuser@example.com",
  "password": "password123"
}

RESPONSE (Success):
{
  "status": true,
  "message": "User registered successfully"
}

RESPONSE (Error - Duplicate Email):
{
  "status": false,
  "message": "Email already registered"
}
```

### User Login
```
REQUEST:
POST /dotrybe/api/user_login.php HTTP/1.1
Host: 10.0.2.2
Content-Type: application/json

{
  "email": "testuser@example.com",
  "password": "password123"
}

RESPONSE (Success):
{
  "status": true,
  "message": "Login successful",
  "user": {
    "id": 1,
    "name": "Test User",
    "email": "testuser@example.com"
  }
}

RESPONSE (Error - Invalid Password):
{
  "status": false,
  "message": "Invalid password"
}
```

### Admin Login
```
REQUEST:
POST /dotrybe/api/admin_login.php HTTP/1.1
Host: 10.0.2.2
Content-Type: application/json

{
  "email": "dotrybedigitalagency@gmail.com",
  "password": "adminpassword"
}

RESPONSE (Success):
{
  "status": true,
  "message": "Admin login successful",
  "role": "admin"
}
```

### Forgot Password
```
REQUEST:
POST /dotrybe/api/forgot_password.php HTTP/1.1
Host: 10.0.2.2
Content-Type: application/json

{
  "email": "testuser@example.com",
  "new_password": "newpassword123"
}

RESPONSE (Success):
{
  "status": true,
  "message": "Password reset successful"
}

RESPONSE (Error - User Not Found):
{
  "status": false,
  "message": "User not found"
}
```

## UI State Changes

### MainActivity - User Login Tab Selected
```
┌─────────────────────────────────────┐
│       USER LOGIN TAB (Selected)      │
├─────────────────────────────────────┤
│  Logo                               │
│  "Digital Marketing Platform"       │
│                                     │
│  ┌─────────────┬───────────────┐   │
│  │ User Login  │ Admin Login   │   │
│  │   (BOLD)    │   (GRAY)      │   │
│  └─────────────┴───────────────┘   │
│  ════════════════════════════════   │
│  (indicator under User Login)       │
│                                     │
│  ┌──────────────────────────────┐  │
│  │ 📧 Enter your email          │  │
│  └──────────────────────────────┘  │
│  ┌──────────────────────────────┐  │
│  │ 🔒 Enter your password       │  │
│  └──────────────────────────────┘  │
│                                     │
│  ┌─────────────────────────────┐   │
│  │ Forgot Password?            │◄── VISIBLE
│  └─────────────────────────────┘   │
│                                     │
│  ┌──────────────────────────────┐  │
│  │         LOGIN BUTTON         │  │
│  └──────────────────────────────┘  │
│                                     │
│  Don't have account? Sign Up    ◄── VISIBLE
│                                     │
└─────────────────────────────────────┘
```

### MainActivity - Admin Login Tab Selected
```
┌─────────────────────────────────────┐
│       ADMIN LOGIN TAB (Selected)     │
├─────────────────────────────────────┤
│  Logo                               │
│  "Digital Marketing Platform"       │
│                                     │
│  ┌─────────────┬───────────────┐   │
│  │ User Login  │ Admin Login   │   │
│  │   (GRAY)    │   (BOLD)      │   │
│  └─────────────┴───────────────┘   │
│                  ═══════════════    │
│          (indicator under Admin)    │
│                                     │
│  ┌──────────────────────────────┐  │
│  │ 📧 Enter your email          │  │
│  └──────────────────────────────┘  │
│  ┌──────────────────────────────┐  │
│  │ 🔒 Enter your password       │  │
│  └──────────────────────────────┘  │
│                                     │
│  [ON/OFF] Admin Toggle        ◄── VISIBLE
│                                     │
│  ┌──────────────────────────────┐  │
│  │         LOGIN BUTTON         │  │
│  └──────────────────────────────┘  │
│                                     │
│  Forgot Password? (HIDDEN)       X  │
│  Sign Up Section (HIDDEN)        X  │
│                                     │
└─────────────────────────────────────┘
```

## Error Handling Flow

```
┌──────────────────────────────────────────────────────┐
│            ERROR HANDLING STRATEGY                    │
└──────────────────────────────────────────────────────┘

Network Error
├─ HTTP Request Fails (IOException)
│  └─► Show Toast: "Network error: [error message]"
│      └─ Suggest: Check XAMPP is running
│
Server Response Error
├─ Invalid JSON Response
│  └─► Show Toast: "Invalid server response: [error]"
│      └─ Suggest: Check PHP file syntax
│
├─ Status = false
│  └─► Show Toast: "[API error message]"
│      ├─ "User not found"
│      ├─ "Invalid password"
│      └─ "Email already registered"
│
Validation Error (Client-side)
├─ Empty Fields
│  └─► Show Toast: "Please fill all required fields"
│
├─ Password Mismatch
│  └─► Show Toast: "Passwords do not match"
│
└─ Password Too Short
   └─► Show Toast: "Password must be at least 6 characters"
```

## Code Execution Flow

```
app.onCreate()
│
├─► Initialize UI Components
│   ├─ emailInput = findViewById(...)
│   ├─ passwordInput = findViewById(...)
│   ├─ userLoginTab, adminLoginTab
│   └─ loginBtn, signUpBtn, forgotPasswordBtn
│
├─► Set Click Listeners
│   ├─ loginBtn → performLogin()
│   ├─ signUpBtn → startActivity(SignUpActivity)
│   ├─ forgotPasswordBtn → startActivity(ForgotPasswordActivity)
│   ├─ userLoginTab → updateTabUI()
│   └─ adminLoginTab → updateTabUI()
│
└─► User Interactions
    │
    ├─ Click Login
    │  └─► performLogin()
    │      ├─ Validate input
    │      ├─ Create JSON request
    │      ├─ Make HTTP POST
    │      └─ Handle response
    │          ├─ onFailure: Show network error
    │          └─ onResponse: Parse JSON & navigate
    │
    ├─ Switch Tab
    │  └─► updateTabUI()
    │      ├─ Change indicator position
    │      ├─ Update text styling
    │      └─ Show/hide components
    │
    └─ Click Forgot Password
       └─► startActivity(ForgotPasswordActivity)
           └─ [Similar flow as above]
```

This visual guide helps understand the complete authentication flow from UI to database!
