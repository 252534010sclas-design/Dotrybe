# Dotrybe Authentication Integration Guide

## Overview
This document explains the complete authentication flow integration between the Android mobile app and the PHP backend for the Dotrybe platform.

## System Architecture

### User Flows

#### 1. **User Sign Up**
```
SignUpActivity (UI) → signup.php API → users table (Database)
```
- User enters: Name, Email, Password
- App validates input (non-empty, password >= 6 characters)
- API hashes password using PASSWORD_DEFAULT
- Data stored in `users` table
- Success response returns user confirmation

#### 2. **User Login**
```
MainActivity (User Tab) → user_login.php API → users table lookup → UserDashboardActivity
```
- User enters: Email, Password
- Selected: User Login tab
- API queries `users` table by email
- Verifies password using password_verify()
- Returns: user_id, name, email
- SharedPreferences stores: is_logged_in=true, user_role=user, user_id, user_name, user_email

#### 3. **Admin Login**
```
MainActivity (Admin Tab) → admin_login.php API → admins table lookup → AdminDashboardActivity
```
- Admin enters: Email, Password
- Selected: Admin Login tab
- API queries `admins` table by email
- Verifies password using password_verify()
- Returns: role=admin
- SharedPreferences stores: is_logged_in=true, user_role=admin, user_email

#### 4. **Forgot Password**
```
ForgotPasswordActivity (UI) → forgot_password.php API → users table (UPDATE) → MainActivity
```
- User enters: Email, New Password, Confirm Password
- App validates passwords match and >= 6 characters
- API hashes new password
- Updates `users` table password field
- User redirected to login screen

## Java Classes Modified

### 1. MainActivity.java
**Location**: `app/src/main/java/com/example/dotrybe/MainActivity.java`

**Changes**:
- Added OkHttpClient for HTTP requests
- Added performLogin() method with two flows (User vs Admin)
- Integrated with SharedPreferences for session management
- Tab switching between User and Admin login
- API URL constants:
  - User: `http://10.0.2.2/dotrybe/api/user_login.php`
  - Admin: `http://10.0.2.2/dotrybe/api/admin_login.php`

**Key Methods**:
```java
performLogin()  // Makes API call based on selected tab
updateTabUI()   // Updates UI when switching tabs
```

### 2. SignUpActivity.java
**Location**: `app/src/main/java/com/example/dotrybe/SignUpActivity.java`

**Changes**:
- Added OkHttpClient for HTTP requests
- Form fields: name, email, password
- Validation: all fields non-empty, password >= 6 chars
- sendSignUpRequest() method calls `signup.php`
- On success, returns to MainActivity login screen
- API URL: `http://10.0.2.2/dotrybe/api/signup.php`

### 3. ForgotPasswordActivity.java
**Location**: `app/src/main/java/com/example/dotrybe/ForgotPasswordActivity.java`

**Changes**:
- Form fields: email, new password, confirm password
- Validation: passwords match, >= 6 characters
- sendResetRequest() method calls `forgot_password.php`
- On success, returns to MainActivity login screen
- API URL: `http://10.0.2.2/dotrybe/api/forgot_password.php`

## Layout Files

### activity_main.xml
**Location**: `app/src/main/res/layout/activity_main.xml`

**Components**:
- Logo ImageView
- Two tabs: "User Login" | "Admin Login" (with animated indicator)
- Email input field (visible for both)
- Password input field (visible for both)
- "Forgot Password?" link (User only)
- Login button
- "Don't have an account? Sign Up" link (User only)
- Admin toggle switch (Admin only)

### activity_sign_up.xml
**Location**: `app/src/main/res/layout/activity_sign_up.xml`

**Components**:
- Logo
- "Create Account" title
- Name input
- Email input
- Password input
- Sign Up button
- "Already have an account? Login" link

### activity_forgot_password.xml
**Location**: `app/src/main/res/layout/activity_forgot_password.xml`

**Components**:
- Toolbar with back button
- Email input
- New password input
- Confirm password input
- Send Reset button

## PHP Backend

### 1. signup.php
**Endpoint**: `/dotrybe/api/signup.php`

**Request** (POST):
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Response** (Success):
```json
{
  "status": true,
  "message": "User registered successfully"
}
```

**Response** (Error):
```json
{
  "status": false,
  "message": "Email already registered" | "Registration failed"
}
```

**Database Operation**:
- Checks if email exists
- Hashes password with PASSWORD_DEFAULT
- Inserts into `users` (id, name, email, password, created_at)

### 2. user_login.php
**Endpoint**: `/dotrybe/api/user_login.php`

**Request** (POST):
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response** (Success):
```json
{
  "status": true,
  "message": "Login successful",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com"
  }
}
```

**Database Operation**:
- Queries `users` table by email
- Verifies password using password_verify()
- Returns user details if valid

### 3. admin_login.php
**Endpoint**: `/dotrybe/api/admin_login.php`

**Request** (POST):
```json
{
  "email": "admin@example.com",
  "password": "adminpass"
}
```

**Response** (Success):
```json
{
  "status": true,
  "message": "Admin login successful",
  "role": "admin"
}
```

**Database Operation**:
- Queries `admins` table by email
- Verifies password using password_verify()

### 4. forgot_password.php
**Endpoint**: `/dotrybe/api/forgot_password.php`

**Request** (POST):
```json
{
  "email": "john@example.com",
  "new_password": "newpassword123"
}
```

**Response** (Success):
```json
{
  "status": true,
  "message": "Password reset successful"
}
```

**Database Operation**:
- Finds user by email
- Hashes new password
- Updates `users` password field

### 5. db.php
**Location**: `/dotrybe/api/db.php`

**Configuration**:
```php
$host = "localhost";
$user = "root";
$pass = "";
$db   = "dotrybe";
```

**Function**: `connectDB()` - Establishes MySQL connection

## Database Schema

### users table
```sql
CREATE TABLE `users` (
  `id` int(11) PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL UNIQUE,
  `password` varchar(255) NOT NULL,
  `created_at` timestamp DEFAULT current_timestamp()
);
```

### admins table
```sql
CREATE TABLE `admins` (
  `id` int(11) PRIMARY KEY AUTO_INCREMENT,
  `email` varchar(150) NOT NULL UNIQUE,
  `password` varchar(255) NOT NULL,
  `role` varchar(50) DEFAULT 'admin',
  `created_at` timestamp DEFAULT current_timestamp()
);
```

## Default Admin Credentials
**Email**: `dotrybedigitalagency@gmail.com`
**Password**: (Set during database initialization - use `forgot_password.php` to reset if needed)

## SharedPreferences Data Structure
**Preference File**: `login_prefs`

**Keys**:
- `is_logged_in` (boolean) - Session active status
- `user_role` (string) - "user" or "admin"
- `user_email` (string) - Logged-in email
- `user_id` (int) - User ID (user role only)
- `user_name` (string) - User full name (user role only)

## Network Configuration

### Emulator Testing
- Use `http://10.0.2.2/` to access localhost from Android emulator
- Physical device: Use actual server IP

### API Base URL Pattern
```
http://10.0.2.2/dotrybe/api/[endpoint].php
```

## Security Notes

1. **Password Hashing**: All passwords use PHP's `password_hash()` with PASSWORD_DEFAULT algorithm
2. **Password Verification**: Uses `password_verify()` for secure comparison
3. **Email Validation**: Basic validation in app, unique constraint in database
4. **Session Management**: Uses SharedPreferences (consider adding token-based auth in production)

## Testing Checklist

### Sign Up Flow
- [ ] User can enter name, email, password
- [ ] Validation rejects empty fields
- [ ] Validation rejects password < 6 characters
- [ ] Success message shows and returns to login
- [ ] Duplicate email shows error
- [ ] Data appears in database `users` table

### User Login Flow
- [ ] Can switch to "User Login" tab
- [ ] "Forgot Password" link visible
- [ ] "Sign Up" section visible
- [ ] Email/password validation works
- [ ] Correct credentials login successfully
- [ ] User data saved to SharedPreferences
- [ ] Navigates to UserDashboardActivity

### Admin Login Flow
- [ ] Can switch to "Admin Login" tab
- [ ] "Forgot Password" link hidden
- [ ] "Sign Up" section hidden
- [ ] Admin toggle switch visible
- [ ] Correct admin credentials login successfully
- [ ] Admin role saved to SharedPreferences
- [ ] Navigates to AdminDashboardActivity

### Forgot Password Flow
- [ ] Can access from login screen
- [ ] Can enter email, new password, confirm
- [ ] Validation requires matching passwords
- [ ] Validation requires password >= 6 chars
- [ ] Success updates database
- [ ] User can login with new password

## Troubleshooting

### Network Errors
- **Problem**: "Network error" toast
- **Solution**: 
  - Check XAMPP is running
  - Verify API URLs are correct
  - For emulator: use `10.0.2.2` not `localhost`

### Invalid Server Response
- **Problem**: JSON parse error
- **Solution**:
  - Check PHP API returns valid JSON
  - Verify db.php connection is working
  - Check server logs in XAMPP

### Password Verification Failed
- **Problem**: "Invalid password" despite correct credentials
- **Solution**:
  - Verify password was hashed correctly on signup
  - Check database `password` column contains valid hash

### Email Already Registered
- **Problem**: Cannot sign up with valid email
- **Solution**:
  - Check email doesn't exist in `users` table
  - Verify email UNIQUE constraint

## Future Enhancements

1. **Token-Based Auth**: Replace SharedPreferences with JWT tokens
2. **Biometric Login**: Add fingerprint/face recognition
3. **Email Verification**: Send confirmation email on signup
4. **Password Requirements**: Enforce stronger password rules
5. **Rate Limiting**: Prevent brute force login attempts
6. **Refresh Tokens**: Implement auto-refresh for expired sessions
7. **SSL/TLS**: Use HTTPS for production
8. **OAuth Integration**: Support social media login
