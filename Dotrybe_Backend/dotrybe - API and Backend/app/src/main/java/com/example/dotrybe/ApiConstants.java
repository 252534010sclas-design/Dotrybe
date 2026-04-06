package com.example.dotrybe;

/**
 * Centralized configuration for API endpoints and base URLs
 * Change the BASE_URL here to switch between:
 * - Emulator: http://10.107.19.53
 * - Local Machine: http://localhost (if running on same PC)
 * - Local IP: http://10.107.19.53 (for physical devices or remote access)
 */

/**
 * Centralized configuration for API endpoints and base URLs
 * Change the BASE_URL here to switch between:
 * - Emulator: http://10.107.19.53
 * - Local Machine: http://localhost (if running on same PC)
 * - Local IP: http://10.107.19.53 (for physical devices or remote access)
 */
 
public class ApiConstants {
    
    // ============================================
    // CHANGE THIS TO SWITCH ALL ENDPOINTS AT ONCE
    // ============================================
    // For Emulator: use "http://10.107.19.53"
    // For Localhost: use "http://localhost"
    // For Local Network IP: use "http://10.107.19.53"
    private static final String BASE_URL = "http://10.107.19.53";
    // Python FastAPI Backend (running on different port than PHP backend)
        private static final String AI_BACKEND_URL = "http://10.107.19.53:8000";
    // API Endpoints
    public static final String SIGNUP_URL = BASE_URL + "/dotrybe/api/signup.php";
    public static final String USER_LOGIN_URL = BASE_URL + "/dotrybe/api/user_login.php";
    public static final String ADMIN_LOGIN_URL = BASE_URL + "/dotrybe/api/admin_login.php";
    public static final String FORGOT_PASSWORD_URL = BASE_URL + "/dotrybe/api/forgot_password.php";
    public static final String REQUEST_PASSWORD_RESET_URL = BASE_URL + "/dotrybe/api/request_password_reset.php";
    
    // Booking endpoints
    public static final String GET_ALL_BOOKINGS_URL = BASE_URL + "/dotrybe/api/get_all_bookings.php";
    public static final String GET_ADMIN_DASHBOARD_STATS_URL = BASE_URL + "/dotrybe/api/get_admin_dashboard_stats.php";
    public static final String GET_USER_BOOKINGS_URL = BASE_URL + "/dotrybe/api/get_user_bookings.php";
    public static final String BOOK_SERVICE_URL = BASE_URL + "/dotrybe/api/book_service.php";
    public static final String CANCEL_BOOKING_URL = BASE_URL + "/dotrybe/api/cancel_booking.php";
    public static final String GET_SERVICES_URL = BASE_URL + "/dotrybe/api/get_services.php";
    public static final String GET_CONTACT_REQUESTS_URL = BASE_URL + "/dotrybe/api/get_contact_requests.php";
    public static final String SEND_CONTACT_REQUEST_URL = BASE_URL + "/dotrybe/api/send_contact_request.php";
    public static final String GET_NOTIFICATIONS_URL = BASE_URL + "/dotrybe/api/get_notifications.php";
    public static final String SEND_NOTIFICATION_URL = BASE_URL + "/dotrybe/api/send_notification.php";
    public static final String MARK_NOTIFICATION_READ_URL = BASE_URL + "/dotrybe/api/mark_notification_read.php";

    public static final String GET_ADMIN_PROFILE_URL = BASE_URL + "/dotrybe/api/get_admin_profile.php";
    public static final String UPDATE_ADMIN_PROFILE_URL = BASE_URL + "/dotrybe/api/update_admin_profile.php";
    public static final String GET_USER_PROFILE_URL = BASE_URL + "/dotrybe/api/get_user_profile.php";
    public static final String UPDATE_USER_PROFILE_URL = BASE_URL + "/dotrybe/api/update_user_profile.php";
    public static final String ADD_SERVICE_URL = BASE_URL + "/dotrybe/api/add_service.php";
    public static final String UPDATE_SERVICE_URL = BASE_URL + "/dotrybe/api/update_service.php";
    public static final String DELETE_SERVICE_URL = BASE_URL + "/dotrybe/api/delete_service.php";
    
    // AI Module endpoints (FastAPI Python backend via PHP proxies)
    public static final String SEO_ANALYZE_URL = BASE_URL + "/dotrybe/api/seo_analyze.php";
    public static final String GENERATE_CONTENT_URL = BASE_URL + "/dotrybe/api/generate_content.php";
    public static final String GENERATE_SCRIPT_URL = BASE_URL + "/dotrybe/api/generate_script.php";
    
    // Constants for SharedPreferences
    public static final String PREF_NAME = "login_prefs";
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";
    public static final String PREF_USER_ROLE = "user_role";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_NAME = "user_name";
    
    // User Roles
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";
    // Broadcast action when a booking is created successfully
    public static final String ACTION_BOOKING_CREATED = "com.example.dotrybe.ACTION_BOOKING_CREATED";
    // Broadcast action when services are added/updated by admin
    public static final String ACTION_SERVICE_UPDATED = "com.example.dotrybe.ACTION_SERVICE_UPDATED";
}
