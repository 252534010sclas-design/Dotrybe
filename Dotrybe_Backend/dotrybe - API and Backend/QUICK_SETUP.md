# Dotrybe Authentication - Quick Setup Guide

## Prerequisites
1. XAMPP installed and running (Apache + MySQL)
2. Android Studio with Android SDK
3. Android Emulator or physical device

## Server Setup

### 1. Database Setup
1. Open phpMyAdmin: `http://localhost/phpmyadmin`
2. Import the database:
   - Create new database: `dotrybe`
   - Import `dotrybe.sql` file
3. Verify tables created:
   - `users` (for regular users)
   - `admins` (for administrators)

### 2. PHP API Setup
1. Ensure files exist in `C:\xampp\htdocs\dotrybe\api\`:
   - ✓ `db.php` - Database connection
   - ✓ `signup.php` - User registration
   - ✓ `user_login.php` - User authentication
   - ✓ `admin_login.php` - Admin authentication
   - ✓ `forgot_password.php` - Password reset

2. Verify XAMPP Apache is running
3. Test API (should return JSON):
   - Visit: `http://localhost/dotrybe/api/admin_login.php`
   - Should show error (expected - needs POST data)

### 3. Default Admin Account
- **Email**: `dotrybedigitalagency@gmail.com`
- **Password**: Available in database after import
- Can be reset using forgot_password.php

## Mobile App Setup

### 1. Android Studio Project
1. Open project in Android Studio
2. Wait for Gradle sync to complete
3. Verify no build errors

### 2. API URL Configuration
- **For Emulator**: `http://10.0.2.2/dotrybe/api/`
- **For Physical Device**: Replace `10.0.2.2` with your computer's IP address

**Current URLs in code**:
```java
USER_LOGIN_URL = "http://10.0.2.2/dotrybe/api/user_login.php";
ADMIN_LOGIN_URL = "http://10.0.2.2/dotrybe/api/admin_login.php";
SIGNUP_URL = "http://10.0.2.2/dotrybe/api/signup.php";
FORGOT_URL = "http://10.0.2.2/dotrybe/api/forgot_password.php";
```

### 3. Internet Permission
Verify in `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```
✓ Already included

## Testing the Integration

### Test Case 1: Sign Up New User
1. Run the app
2. Click "Sign Up"
3. Enter:
   - Name: `Test User`
   - Email: `testuser@example.com`
   - Password: `password123`
4. Click "Sign Up"
5. **Expected**: Success message, returns to login
6. **Verify**: New user in database:
   ```sql
   SELECT * FROM users WHERE email = 'testuser@example.com';
   ```

### Test Case 2: User Login
1. Click "User Login" tab (should be default)
2. Enter:
   - Email: `testuser@example.com`
   - Password: `password123`
3. Click "Login"
4. **Expected**: Navigates to UserDashboardActivity
5. **Verify**: Check SharedPreferences data saved

### Test Case 3: Admin Login
1. Click "Admin Login" tab
2. Enter:
   - Email: `dotrybedigitalagency@gmail.com`
   - Password: `[admin password from database]`
3. Click "Login"
4. **Expected**: Navigates to AdminDashboardActivity
5. **Verify**: Tab shows only password, no forgot password link

### Test Case 4: Forgot Password
1. From login, click "Forgot Password?" link
2. Enter:
   - Email: `testuser@example.com`
   - New Password: `newpassword123`
   - Confirm Password: `newpassword123`
3. Click "Send Reset"
4. **Expected**: Success message, returns to login
5. **Verify**: Can login with new password
6. **Verify**: Database password updated:
   ```sql
   SELECT * FROM users WHERE email = 'testuser@example.com';
   ```

### Test Case 5: Wrong Credentials
1. Try login with:
   - Email: `testuser@example.com`
   - Password: `wrongpassword`
2. **Expected**: "Invalid password" message

### Test Case 6: Non-existent User
1. Try login with:
   - Email: `nonexistent@example.com`
   - Password: `anypassword`
2. **Expected**: "User not found" message

## Troubleshooting

### Issue: "Network error" messages

**Solution 1**: Check XAMPP is running
- Verify Apache service is running
- Check MySQL is running
- Try accessing `http://localhost/phpmyadmin`

**Solution 2**: Check API URLs
- For emulator: Use `10.0.2.2` instead of `localhost`
- For physical device: Use computer's local IP (e.g., `192.168.1.100`)

**Solution 3**: Network connectivity
- Emulator must have internet access
- Check firewall isn't blocking Apache (port 80)

### Issue: "Invalid server response"

**Causes & Solutions**:
1. **PHP syntax error**: Check XAMPP error logs
2. **Database not found**: Verify `dotrybe` database exists
3. **db.php connection failed**: Check MySQL is running
4. **Wrong URL**: Verify API endpoint path

**Debug**: Test directly in browser:
```
POST to: http://localhost/dotrybe/api/admin_login.php
Body: {"email":"test@test.com","password":"test"}
Headers: Content-Type: application/json
```

### Issue: "Email already registered"

**Solution**: 
- Email exists in database
- Use different email or reset password if it's your account
- Or delete the record from database:
  ```sql
  DELETE FROM users WHERE email = 'duplicate@example.com';
  ```

### Issue: Password not updating in forgot password

**Solution**:
1. Verify email exists in users table
2. Check SQL error in XAMPP logs
3. Verify password field allows 255 characters
4. Try resetting admin password instead to test API

### Issue: Can't access from physical device

**Solution**:
1. Find your computer's IP: `ipconfig` (Windows) or `ifconfig` (Mac/Linux)
2. Update API URLs in Java code:
   ```java
   private static final String USER_LOGIN_URL = "http://192.168.1.100/dotrybe/api/user_login.php";
   // etc.
   ```
3. Ensure device is on same network
4. Check firewall allows port 80

## File Structure

```
Dotrybe/
├── app/src/main/
│   ├── java/com/example/dotrybe/
│   │   ├── MainActivity.java (UPDATED)
│   │   ├── SignUpActivity.java (UPDATED)
│   │   ├── ForgotPasswordActivity.java (UPDATED)
│   │   ├── UserDashboardActivity.java
│   │   └── AdminDashboardActivity.java
│   └── res/layout/
│       ├── activity_main.xml (VERIFIED - no changes needed)
│       ├── activity_sign_up.xml (VERIFIED - no changes needed)
│       └── activity_forgot_password.xml (VERIFIED - no changes needed)
├── AUTHENTICATION_INTEGRATION.md (NEW - complete guide)
└── QUICK_SETUP.md (THIS FILE)

c:\xampp\htdocs\dotrybe\api\
├── db.php (VERIFIED)
├── signup.php (VERIFIED)
├── user_login.php (VERIFIED)
├── admin_login.php (VERIFIED)
└── forgot_password.php (VERIFIED)
```

## Key Changes Made

### Java Code Updates
1. **MainActivity.java**
   - Added OkHttpClient for HTTP requests
   - Added performLogin() method
   - Integrated SharedPreferences for session management
   - Tab switching logic for User/Admin

2. **SignUpActivity.java**
   - Added full signup API integration
   - Form validation (email, password, name)
   - Error handling and success feedback

3. **ForgotPasswordActivity.java**
   - Enhanced password validation
   - Added error handling
   - Improved user feedback

### No Layout Changes Needed
- ✓ activity_main.xml - Already has all required elements
- ✓ activity_sign_up.xml - Already has all form fields
- ✓ activity_forgot_password.xml - Already properly configured

## Data Flow Diagram

```
┌─────────────────────────────────────────────────────┐
│           Android Application                        │
├─────────────────────────────────────────────────────┤
│                                                       │
│  MainActivity (User/Admin Login)                     │
│      ↓                ↓                              │
│   User Tab      Admin Tab                           │
│      ↓                ↓                              │
│  User Login    Admin Login                          │
│      ↓                ↓                              │
└─────┼────────────────┼──────────────────────────────┘
      │                │
      ↓                ↓
   user_login.php   admin_login.php
      │                │
      ↓                ↓
   ┌──────────────────────────────────────┐
   │    MySQL Database (localhost)         │
   ├──────────────────────────────────────┤
   │  users table    │   admins table      │
   │  id, name, ...  │   id, email, ...    │
   └──────────────────────────────────────┘

SignUp Flow:
SignUpActivity → signup.php → users table (INSERT)

Forgot Password Flow:
ForgotPasswordActivity → forgot_password.php → users table (UPDATE password)
```

## Next Steps

1. ✓ Import database schema
2. ✓ Verify all PHP files in place
3. ✓ Update Java code (DONE)
4. Run and test the app
5. Create accounts and test all flows
6. Check database for correct data storage

## Support

For issues:
1. Check XAMPP error logs: `C:\xampp\apache\logs\error.log`
2. Check PHP error logs: `C:\xampp\php\logs\php_error_log`
3. Test APIs with Postman or cURL
4. Review AUTHENTICATION_INTEGRATION.md for detailed info
