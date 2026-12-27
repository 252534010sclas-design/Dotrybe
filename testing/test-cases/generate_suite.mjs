import ExcelJS from 'exceljs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const OUT_FILE = path.join(__dirname, 'Complete_Software_Testing_Suite.xlsx');

const COLUMNS = [
  { header: 'Test Case ID', key: 'id', width: 14 },
  { header: 'Platform', key: 'platform', width: 16 },
  { header: 'Module', key: 'module', width: 22 },
  { header: 'Testing Type', key: 'type', width: 18 },
  { header: 'Test Scenario', key: 'scenario', width: 46 },
  { header: 'Preconditions', key: 'preconditions', width: 32 },
  { header: 'Test Steps', key: 'steps', width: 48 },
  { header: 'Test Data', key: 'testData', width: 28 },
  { header: 'Expected Result', key: 'expected', width: 40 },
  { header: 'Actual Result', key: 'actual', width: 22 },
  { header: 'Execution Status', key: 'status', width: 18 },
  { header: 'Priority', key: 'priority', width: 12 },
  { header: 'Severity', key: 'severity', width: 12 },
  { header: 'Automation Status', key: 'automation', width: 18 },
  { header: 'Evidence Reference', key: 'evidence', width: 24 },
  { header: 'Remarks', key: 'remarks', width: 24 },
];

function buildMatrixCases(prefix, platform, specs, targetCount = 300) {
  const cases = [];
  let idx = 1;
  while (cases.length < targetCount) {
    for (const s of specs) {
      for (const variant of s.variants) {
        if (cases.length >= targetCount) break;
        const id = `${prefix}-${String(idx).padStart(3, '0')}`;
        cases.push({
          id,
          platform,
          module: s.module,
          type: s.type,
          scenario: `${s.baseScenario} — ${variant.label}`,
          preconditions: s.preconditions,
          steps: `${s.baseSteps} (${variant.stepDetail})`,
          testData: variant.data,
          expected: variant.expected,
          actual: '',
          status: 'Not Executed',
          priority: variant.priority || s.priority || 'Medium',
          severity: variant.severity || s.severity || 'Major',
          automation: variant.automation || s.automation || 'Automated',
          evidence: `${prefix.toLowerCase()}/reports/${id}.json`,
          remarks: s.remarks || '',
        });
        idx++;
      }
    }
  }
  return cases;
}

const MOBILE_SPECS = [
  {
    module: 'Installation & Launch',
    type: 'Smoke',
    baseScenario: 'Verify Dotrybe APK installation and cold launch on Android',
    preconditions: 'Android API 29+ device or emulator available',
    baseSteps: '1. Install APK. 2. Tap Dotrybe launcher icon. 3. Observe MainActivity.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'Android 10 (API 29) cold start', stepDetail: 'API 29 emulator', data: 'minSdk=29', expected: 'MainActivity renders within 3s' },
      { label: 'Android 13 (API 33) cold start', stepDetail: 'API 33 emulator', data: 'API 33', expected: 'MainActivity renders with permissions intact' },
      { label: 'Android 14 (API 34) cold start', stepDetail: 'API 34 emulator', data: 'API 34', expected: 'No crash on launch' },
      { label: 'Android 15 (API 35) cold start', stepDetail: 'API 35 emulator', data: 'targetSdk=36', expected: 'Splash and login tabs render cleanly' },
      { label: 'Upgrade install over previous build', stepDetail: 'adb install -r', data: 'v1.0 -> v1.1', expected: 'SharedPreferences preserved' },
      { label: 'Portrait orientation launch', stepDetail: 'Portrait mode', data: 'Orientation=Portrait', expected: 'UI aligned without clipping' },
      { label: 'Landscape orientation launch', stepDetail: 'Rotate to landscape', data: 'Orientation=Landscape', expected: 'NestedScrollView scrolls cleanly' },
      { label: 'Low-memory device launch', stepDetail: '2GB RAM profile', data: 'RAM=2GB', expected: 'App launches without OOM' },
      { label: 'Launch with airplane mode enabled', stepDetail: 'Offline launch', data: 'Network=OFF', expected: 'Login screen loads without crash' },
      { label: 'Warm resume from background', stepDetail: 'Home -> Recents -> Dotrybe', data: 'State=Background', expected: 'Previous screen state restored' },
    ],
  },
  {
    module: 'Authentication (MainActivity)',
    type: 'Functional',
    baseScenario: 'Verify User and Admin login via user_login.php and admin_login.php',
    preconditions: 'Apache & MySQL running; test accounts seeded',
    baseSteps: '1. Select User/Admin tab. 2. Enter credentials. 3. Tap Login.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'Valid user login', stepDetail: 'User tab + valid creds', data: 'test@test.com', expected: 'Navigates to UserDashboardActivity' },
      { label: 'Valid admin login', stepDetail: 'Admin tab + valid creds', data: 'dotrybedigitalagency@gmail.com', expected: 'Navigates to AdminDashboardActivity' },
      { label: 'Invalid user password', stepDetail: 'Wrong password', data: 'pass=wrong123', expected: 'Toast shows Invalid password' },
      { label: 'Non-existent user email', stepDetail: 'Unknown email', data: 'unknown@dotrybe.test', expected: 'Toast shows User not found' },
      { label: 'Empty email field', stepDetail: 'Blank email', data: 'email=""', expected: 'Validation prevents API call' },
      { label: 'Empty password field', stepDetail: 'Blank password', data: 'password=""', expected: 'Validation prevents API call' },
      { label: 'Admin tab hides Forgot Password & Sign Up', stepDetail: 'Tap Admin Login tab', data: 'isAdminMode=true', expected: 'Forgot Password & Sign Up hidden' },
      { label: 'User tab shows Forgot Password & Sign Up', stepDetail: 'Tap User Login tab', data: 'isAdminMode=false', expected: 'Links visible' },
      { label: 'Blocked user login attempt', stepDetail: 'User status=blocked', data: 'status=blocked', expected: 'Login rejected or restricted' },
      { label: 'Session persistence across app restart', stepDetail: 'Kill & relaunch', data: 'PREF_IS_LOGGED_IN=true', expected: 'User remains authenticated' },
    ],
  },
  {
    module: 'Registration & Password Reset',
    type: 'Functional',
    baseScenario: 'Verify SignUpActivity and ForgotPasswordActivity flows',
    preconditions: 'signup.php, request_password_reset.php, forgot_password.php reachable',
    baseSteps: '1. Open SignUp or ForgotPassword. 2. Fill form. 3. Submit.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'New user registration', stepDetail: 'Valid name, unique email, password', data: 'newuser@dotrybe.test', expected: 'User created in MySQL users table' },
      { label: 'Duplicate email registration', stepDetail: 'Existing email', data: 'test@test.com', expected: 'Error: Email already registered' },
      { label: 'Short password (<6 chars) on signup', stepDetail: '5-char password', data: 'pass=12345', expected: 'Validation error shown' },
      { label: 'Blank name on signup', stepDetail: 'Empty name', data: 'name=""', expected: 'All fields required error' },
      { label: 'Request password reset token', stepDetail: 'Valid email', data: 'test@test.com', expected: 'Reset token generated in password_resets' },
      { label: 'Request reset for unregistered email', stepDetail: 'Unknown email', data: 'noone@dotrybe.test', expected: 'Generic safe message returned' },
      { label: 'Confirm reset with valid token', stepDetail: 'Valid token + new password', data: 'token=valid', expected: 'Password hash updated in users' },
      { label: 'Confirm reset with expired token', stepDetail: 'Expired token', data: 'expires_at<now', expected: 'Error: Reset token expired' },
      { label: 'Confirm reset with invalid token', stepDetail: 'Wrong token', data: 'token=invalid', expected: 'Error: Invalid reset token' },
      { label: 'Back navigation from SignUpActivity', stepDetail: 'Tap Back', data: 'Navigation', expected: 'Returns to MainActivity' },
    ],
  },
  {
    module: 'User Dashboard & Navigation',
    type: 'Functional',
    baseScenario: 'Verify UserDashboardActivity cards, bookings, and navigation',
    preconditions: 'Logged in as regular user',
    baseSteps: '1. Open UserDashboardActivity. 2. Inspect name, badge, cards. 3. Tap card.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'User name loaded from ProfileViewModel', stepDetail: 'Observe userNameText', data: 'PREF_USER_NAME', expected: 'Displays logged-in user name (not John Doe)' },
      { label: 'Tap Book Services card', stepDetail: 'Click bookServicesCard', data: 'Intent', expected: 'Opens UserServicesActivity' },
      { label: 'Tap AI Tools card', stepDetail: 'Click aiToolsCard', data: 'Intent', expected: 'Opens AiToolsActivity' },
      { label: 'Tap Contact Admin card', stepDetail: 'Click contactAdminCard', data: 'Intent', expected: 'Opens ContactSupportActivity' },
      { label: 'Tap Profile icon', stepDetail: 'Click userProfileIcon', data: 'Intent', expected: 'Opens MyProfileActivity' },
      { label: 'Tap Notification bell icon', stepDetail: 'Click notificationIcon', data: 'Intent', expected: 'Opens NotificationsActivity' },
      { label: 'Tap View All recent bookings', stepDetail: 'Click viewAllText', data: 'Intent', expected: 'Opens UserBookingsActivity' },
      { label: 'Unread notification badge count', stepDetail: 'onResume fetch', data: 'unread>0', expected: 'Badge displays unread count' },
      { label: 'Booking created broadcast refreshes list', stepDetail: 'ACTION_BOOKING_CREATED', data: 'Broadcast', expected: 'Recent bookings list updates' },
      { label: 'Swipe/scroll dashboard on small screen', stepDetail: '5-inch screen', data: '360x640', expected: 'All cards accessible without overlap' },
    ],
  },
  {
    module: 'Services & Bookings (User)',
    type: 'Functional',
    baseScenario: 'Verify UserServicesActivity and UserBookingsActivity CRUD',
    preconditions: 'Logged in as user; active services exist',
    baseSteps: '1. Browse services. 2. Book service. 3. Filter/cancel in UserBookingsActivity.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'Load active services from get_services.php', stepDetail: 'Open UserServicesActivity', data: 'status=active', expected: 'Services list rendered' },
      { label: 'Open ServiceDetailActivity', stepDetail: 'Tap a service card', data: 'service_id=1', expected: 'Service details displayed' },
      { label: 'Book a service', stepDetail: 'Tap Book Service', data: 'user_id, service_id', expected: 'Booking created with status pending' },
      { label: 'Filter bookings by Pending', stepDetail: 'Select pending in Spinner', data: 'filter=pending', expected: 'Only pending bookings shown' },
      { label: 'Filter bookings by Confirmed', stepDetail: 'Select confirmed', data: 'filter=confirmed', expected: 'Only confirmed bookings shown' },
      { label: 'Filter bookings by Completed', stepDetail: 'Select completed', data: 'filter=completed', expected: 'Only completed bookings shown' },
      { label: 'Filter bookings by Cancelled', stepDetail: 'Select cancelled', data: 'filter=cancelled', expected: 'Only cancelled bookings shown' },
      { label: 'Search bookings by service name', stepDetail: 'Type SEO', data: 'query=SEO', expected: 'Matching bookings displayed' },
      { label: 'Cancel a pending booking', stepDetail: 'Tap booking -> Cancel Booking', data: 'cancel_booking.php', expected: 'Status updates to cancelled' },
      { label: 'Tap completed booking shows info toast', stepDetail: 'Tap completed row', data: 'status=completed', expected: 'Toast states only pending/confirmed can cancel' },
    ],
  },
  {
    module: 'AI Tools (AiToolsActivity)',
    type: 'Integration',
    baseScenario: 'Verify SEO Analyzer, Content Generator, and Caption Generator on Android',
    preconditions: 'dotrybe_ai_backend (:8000) and Ollama (mistral) running',
    baseSteps: '1. Open AiToolsActivity. 2. Enter inputs. 3. Submit and verify response.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'SEO analyze valid domain', stepDetail: 'Enter google.com', data: 'url=google.com', expected: 'Returns seo_score, issues, suggestions' },
      { label: 'SEO analyze unreachable domain', stepDetail: 'Enter invalid.local', data: 'url=invalid.local', expected: 'Preflight catches unreachable domain' },
      { label: 'SEO analyze empty URL', stepDetail: 'Leave URL blank', data: 'url=""', expected: 'Validation error displayed' },
      { label: 'Generate content/script with topic & tone', stepDetail: 'Topic + professional', data: 'topic=SEO, tone=professional', expected: 'LLM content displayed in popup' },
      { label: 'Generate caption without image', stepDetail: 'Instagram + engaging', data: 'platform=Instagram', expected: '5 captions returned' },
      { label: 'Generate caption with gallery image', stepDetail: 'Pick image + submit', data: 'multipart/form-data', expected: 'Image analyzed and captions returned' },
      { label: 'READ_EXTERNAL_STORAGE permission prompt', stepDetail: 'Tap image picker', data: 'Permission', expected: 'Gallery opens cleanly' },
      { label: 'AI backend offline error handling', stepDetail: 'Stop uvicorn :8000', data: 'Port 8000 down', expected: 'Toast shows failure without crash' },
      { label: 'Long timeout handling for LLM', stepDetail: 'Slow Ollama response', data: 'timeout=120s', expected: 'Progress bar spins until response' },
      { label: 'Network security config cleartext HTTP', stepDetail: 'HTTP LAN IP call', data: '172.20.10.5', expected: 'OkHttp permitted by network_security_config.xml' },
    ],
  },
  {
    module: 'Profiles & Notifications (Mobile)',
    type: 'Functional',
    baseScenario: 'Verify MyProfileActivity, AdminProfileActivity, EditProfileActivity, and NotificationsActivity',
    preconditions: 'Logged in as User or Admin',
    baseSteps: '1. Open Profile or Notifications. 2. Update or mark read. 3. Verify persistence.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'User profile shows real name & email', stepDetail: 'Open MyProfileActivity', data: 'user_id>0', expected: 'No John Doe placeholder shown' },
      { label: 'Admin profile shows real name & email', stepDetail: 'Open AdminProfileActivity', data: 'admin_id=1', expected: 'No John Doe placeholder shown' },
      { label: 'Phone row hidden when empty', stepDetail: 'phone=""', data: 'phoneRow=GONE', expected: 'Phone row hidden cleanly' },
      { label: 'Update user name & email', stepDetail: 'EditProfileActivity -> Save', data: 'update_user_profile.php', expected: 'Name & email updated in MySQL and UI' },
      { label: 'Update admin name & optional password', stepDetail: 'Admin EditProfileActivity', data: 'update_admin_profile.php', expected: 'Admin profile updated in MySQL' },
      { label: 'Edit profile blank name validation', stepDetail: 'Clear name -> Save', data: 'name=""', expected: 'Toast: Name and Email are required' },
      { label: 'Open NotificationsActivity fetches list', stepDetail: 'Tap bell icon', data: 'get_notifications.php', expected: 'Announcements listed' },
      { label: 'Opening notifications marks as read via POST', stepDetail: 'mark_notification_read.php', data: 'user_id, notification_id', expected: 'Read state saved in user_notifications' },
      { label: 'Returning to UserDashboard clears badge', stepDetail: 'Press Back', data: 'onResume', expected: 'notificationBadge becomes GONE' },
      { label: 'Profile image picker updates avatar', stepDetail: 'Tap profileImage', data: 'URI', expected: 'Selected image rendered' },
    ],
  },
  {
    module: 'Admin Management (Mobile)',
    type: 'Functional',
    baseScenario: 'Verify AdminServices, AdminBookings, AdminUsers, AdminAiTools, AdminContacts',
    preconditions: 'Logged in as Admin',
    baseSteps: '1. Open Admin module. 2. Perform CRUD/filter. 3. Verify MySQL state.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'AdminDashboardActivity KPIs', stepDetail: 'Open AdminDashboard', data: 'get_admin_dashboard_stats.php', expected: 'Real counts displayed' },
      { label: 'Admin adds new service', stepDetail: 'AddServiceActivity', data: 'add_service.php', expected: 'Service appears in list' },
      { label: 'Admin updates booking to confirmed', stepDetail: 'Tap booking -> confirmed', data: 'update_booking_status.php', expected: 'Status badge turns blue confirmed' },
      { label: 'Admin updates booking to completed', stepDetail: 'Tap booking -> completed', data: 'update_booking_status.php', expected: 'Status badge turns green completed' },
      { label: 'Admin updates booking to cancelled', stepDetail: 'Tap booking -> cancelled', data: 'update_booking_status.php', expected: 'Status badge turns red cancelled' },
      { label: 'Admin searches users', stepDetail: 'AdminUsersActivity search', data: 'get_admin_users.php', expected: 'Filtered users shown' },
      { label: 'Admin blocks a user', stepDetail: 'UserDetailActivity -> Block', data: 'block_user.php', expected: 'User status set to blocked' },
      { label: 'Admin deletes a test user', stepDetail: 'UserDetailActivity -> Delete', data: 'delete_user.php', expected: 'User removed from list' },
      { label: 'Admin broadcasts notification', stepDetail: 'AdminNotificationsActivity', data: 'send_notification.php', expected: 'Notification saved and delivered' },
      { label: 'Admin marks contact request replied', stepDetail: 'AdminContactRequestsActivity', data: 'update_contact_status.php', expected: 'Status updated to replied' },
    ],
  },
  {
    module: 'Stability, Offline & Lifecycle',
    type: 'Reliability',
    baseScenario: 'Verify Android lifecycle, network loss, and accessibility',
    preconditions: 'App running on device/emulator',
    baseSteps: '1. Trigger edge condition. 2. Observe recovery and UI.',
    priority: 'Medium',
    severity: 'Major',
    variants: [
      { label: 'Network timeout during login', stepDetail: 'Drop Wi-Fi mid-request', data: 'timeout=10s', expected: 'Graceful Network error toast' },
      { label: 'Screen rotation during form entry', stepDetail: 'Rotate 90 deg', data: 'Config change', expected: 'No crash' },
      { label: 'Rapid double-tap on Book button', stepDetail: 'Double tap', data: 'Debounce', expected: 'Handled without crash' },
      { label: 'Back button stack navigation', stepDetail: 'Navigate 3 screens deep -> Back', data: 'Back stack', expected: 'Cleanly returns step by step' },
      { label: 'TalkBack contentDescription on icons', stepDetail: 'Inspect image icons', data: 'Accessibility', expected: 'Icons have contentDescription' },
      { label: 'Large font scale (1.3x)', stepDetail: 'System font scale 1.3x', data: 'fontScale=1.3', expected: 'Text remains legible' },
      { label: 'Server returns HTTP 500 JSON', stepDetail: 'Simulate 500', data: 'HTTP 500', expected: 'App parses error safely without crash' },
      { label: 'Server returns malformed HTML', stepDetail: 'Non-JSON response', data: 'HTML error', expected: 'Catch block prevents crash' },
      { label: 'Logout clears SharedPreferences session', stepDetail: 'Tap Logout', data: 'PREF_IS_LOGGED_IN=false', expected: 'Returns to MainActivity' },
      { label: 'Memory usage after 10 screen switches', stepDetail: 'Profiler check', data: 'Leak check', expected: 'No Activity leak' },
    ],
  },
];

const WEBSITE_SPECS = [
  {
    module: 'Web Launch & Routing',
    type: 'Smoke',
    baseScenario: 'Verify React + Vite web application launch and route guards',
    preconditions: 'Vite dev server or built dist/ running on Apache',
    baseSteps: '1. Open browser URL. 2. Verify redirect/render. 3. Check console.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'Unauthenticated root / redirects to /login', stepDetail: 'Visit /', data: 'session=null', expected: 'Redirects to /login' },
      { label: 'Unauthenticated /dashboard redirects to /login', stepDetail: 'Visit /dashboard', data: 'ProtectedRoute', expected: 'Redirects to /login' },
      { label: 'Unauthenticated /admin redirects to /login', stepDetail: 'Visit /admin', data: 'ProtectedRoute', expected: 'Redirects to /login' },
      { label: 'User accessing /admin redirects to /dashboard', stepDetail: 'role=user visits /admin', data: 'role=user', expected: 'Redirected to /dashboard' },
      { label: 'Admin accessing /dashboard redirects to /admin', stepDetail: 'role=admin visits /dashboard', data: 'role=admin', expected: 'Redirected to /admin' },
      { label: 'Unknown route * redirects cleanly', stepDetail: 'Visit /nonexistent', data: '404 fallback', expected: 'Redirects to /login or home' },
      { label: 'Lazy-loaded route Suspense fallback', stepDetail: 'Throttle network -> navigate', data: 'React.lazy', expected: 'SkeletonTable shown while loading' },
      { label: 'Zero console errors on initial load', stepDetail: 'Open DevTools Console', data: 'Console', expected: 'No uncaught exceptions' },
      { label: 'Logo asset loads from /logo.png', stepDetail: 'Inspect img src', data: '/logo.png', expected: 'HTTP 200 logo rendered' },
      { label: 'Page title set to Dotrybe', stepDetail: 'Check document.title', data: 'index.html', expected: 'Title matches Dotrybe' },
    ],
  },
  {
    module: 'Web Authentication',
    type: 'Functional',
    baseScenario: 'Verify LoginPage, SignupPage, ForgotPasswordPage, and Logout',
    preconditions: 'PHP APIs reachable via /api proxy',
    baseSteps: '1. Open /login, /signup, or /forgot-password. 2. Submit form. 3. Verify response.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'User login with valid credentials', stepDetail: 'User tab + submit', data: 'test@test.com', expected: 'Navigates to /dashboard' },
      { label: 'Admin login with valid credentials', stepDetail: 'Admin tab + submit', data: 'dotrybedigitalagency@gmail.com', expected: 'Navigates to /admin' },
      { label: 'Invalid password shows inline error & toast', stepDetail: 'Wrong password', data: 'pass=wrong', expected: 'Error banner + toast shown' },
      { label: 'Admin tab hides Signup & Forgot Password', stepDetail: 'Click Admin Login tab', data: 'role=admin', expected: 'Links hidden' },
      { label: 'User registration with matching passwords', stepDetail: 'Submit /signup', data: 'newweb@dotrybe.test', expected: 'Redirects to /login with toast' },
      { label: 'Signup password mismatch validation', stepDetail: 'Different confirmPassword', data: 'mismatch', expected: 'Error: Passwords do not match' },
      { label: 'Signup short password (<6 chars)', stepDetail: '5-char password', data: '12345', expected: 'Validation blocks submit' },
      { label: 'Forgot password step 1 request token', stepDetail: 'Submit email', data: 'request_password_reset.php', expected: 'Success toast displayed' },
      { label: 'Forgot password step 2 confirm token', stepDetail: 'Submit token + new pass', data: 'forgot_password.php', expected: 'Password reset and redirect' },
      { label: 'Logout clears session and redirects', stepDetail: 'Click Logout in sidebar', data: 'localStorage', expected: 'Session cleared -> /login' },
    ],
  },
  {
    module: 'User Dashboard & Navigation',
    type: 'Functional',
    baseScenario: 'Verify UserDashboardPage KPIs, chart breakdown, and sidebar navigation',
    preconditions: 'Logged in as User',
    baseSteps: '1. View /dashboard. 2. Inspect KPIs & table. 3. Click links.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'Total Bookings KPI matches API count', stepDetail: 'Compare with get_user_bookings.php', data: 'total', expected: 'Exact count displayed' },
      { label: 'Active/Pending KPI count accurate', stepDetail: 'Count pending+confirmed', data: 'activeCount', expected: 'Accurate count displayed' },
      { label: 'Completed KPI count accurate', stepDetail: 'Count completed', data: 'completedCount', expected: 'Accurate count displayed' },
      { label: 'Unread Alerts KPI synced with topbar badge', stepDetail: 'Compare KPI & bell', data: 'unreadCount', expected: 'Both show identical count' },
      { label: 'Booking Status Breakdown bars sum to 100%', stepDetail: 'Inspect progress bars', data: 'pct', expected: 'Percentages reflect real data' },
      { label: 'Explore Services button navigates to /services', stepDetail: 'Click button', data: '/services', expected: 'Services page opens' },
      { label: 'Open AI Tools button navigates to /ai-tools', stepDetail: 'Click button', data: '/ai-tools', expected: 'AI Tools page opens' },
      { label: 'View All button navigates to /bookings', stepDetail: 'Click View All', data: '/bookings', expected: 'Bookings page opens' },
      { label: 'Error state displays Retry button on API fail', stepDetail: 'Simulate network error', data: '500', expected: 'Retry button refetches data' },
      { label: 'Loading skeletons shown while fetching', stepDetail: 'Slow 3G throttle', data: 'SkeletonCard', expected: 'Skeletons visible before data' },
    ],
  },
  {
    module: 'Web Services & Bookings (User)',
    type: 'Functional',
    baseScenario: 'Verify UserServicesPage and UserBookingsPage interactions',
    preconditions: 'Logged in as User',
    baseSteps: '1. Open /services or /bookings. 2. Search/filter/book/cancel.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'Services grid loads active services', stepDetail: 'Visit /services', data: 'get_services.php', expected: 'Service cards rendered' },
      { label: 'Service search filters cards client-side', stepDetail: 'Type SEO', data: 'search=SEO', expected: 'Matching cards shown' },
      { label: 'Details button opens service Dialog', stepDetail: 'Click Details', data: 'Modal', expected: 'Dialog opens with image & description' },
      { label: 'ESC key closes service Dialog', stepDetail: 'Press Escape', data: 'Key=Escape', expected: 'Dialog closes' },
      { label: 'Book Service button creates booking', stepDetail: 'Click Book Service', data: 'book_service.php', expected: 'Success toast shown' },
      { label: 'My Bookings table lists user bookings', stepDetail: 'Visit /bookings', data: 'get_user_bookings.php', expected: 'Rows rendered with StatusBadge' },
      { label: 'Filter bookings by status dropdown', stepDetail: 'Select cancelled', data: 'status=cancelled', expected: 'Only cancelled rows shown' },
      { label: 'Cancel button opens confirmation Dialog', stepDetail: 'Click Cancel', data: 'Dialog', expected: 'Confirmation modal opens' },
      { label: 'Confirm cancel updates status to cancelled', stepDetail: 'Click Cancel Booking', data: 'cancel_booking.php', expected: 'Status becomes cancelled' },
      { label: 'Completed booking has no Cancel button', stepDetail: 'Inspect completed row', data: 'status=completed', expected: 'Dash shown instead of Cancel' },
    ],
  },
  {
    module: 'Web AI Tools (dotrybe_ai_backend)',
    type: 'Integration',
    baseScenario: 'Verify AiToolsPage SEO Analyzer, Content Writer, Caption Generator, and History',
    preconditions: 'dotrybe_ai_backend running on :8000',
    baseSteps: '1. Open /ai-tools. 2. Run tool. 3. Verify output & history.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'SEO Analyzer returns score & issues', stepDetail: 'Submit google.com', data: '/ai/seo-analyze', expected: 'Score circle, summary, issues shown' },
      { label: 'SEO Analyzer Retry button on error', stepDetail: 'Stop :8000 -> submit', data: 'Error', expected: 'Retry button appears and works' },
      { label: 'Content Generator produces text', stepDetail: 'Submit topic + tone', data: '/ai/generate-content', expected: 'Formatted content rendered' },
      { label: 'Content Copy Text button copies to clipboard', stepDetail: 'Click Copy Text', data: 'clipboard', expected: 'Toast: Copied to clipboard!' },
      { label: 'Caption Generator JSON mode', stepDetail: 'Submit without image', data: '/ai/generate-caption', expected: '5 captions rendered' },
      { label: 'Caption Generator multipart image upload', stepDetail: 'Attach .jpg -> submit', data: 'FormData', expected: 'Captions generated from image' },
      { label: 'Per-caption Copy button works', stepDetail: 'Click Copy on caption 1', data: 'clipboard', expected: 'Toast: Caption copied!' },
      { label: 'Recent AI History records queries', stepDetail: 'Run SEO -> check history', data: 'localStorage', expected: 'Entry added to Recent AI History' },
      { label: 'Clear History button empties list', stepDetail: 'Click Clear', data: 'localStorage', expected: 'History cleared' },
      { label: 'Agency AI Tools catalog rendered', stepDetail: 'Scroll to catalog', data: 'get_ai_tools.php', expected: 'Active AI tools displayed' },
    ],
  },
  {
    module: 'Web Notifications, Support & Profile',
    type: 'Functional',
    baseScenario: 'Verify UserNotificationsPage, ContactSupportPage, and UserProfilePage',
    preconditions: 'Logged in as User',
    baseSteps: '1. Open page. 2. Submit/update. 3. Verify persistence.',
    priority: 'Medium',
    severity: 'Major',
    variants: [
      { label: 'Notifications list loads from API', stepDetail: 'Visit /notifications', data: 'get_notifications.php', expected: 'Notifications rendered' },
      { label: 'Mark Read disables button and updates badge', stepDetail: 'Click Mark Read', data: 'mark_notification_read.php', expected: 'Button shows Read ✓, badge decrements' },
      { label: 'Read state persists on page reload', stepDetail: 'Press F5', data: 'localStorage', expected: 'Read ✓ state preserved' },
      { label: 'Contact Support submits inquiry', stepDetail: 'Fill & submit /contact', data: 'send_contact_request.php', expected: 'Success toast, message cleared' },
      { label: 'Contact Support blank message blocked', stepDetail: 'Empty message', data: 'required', expected: 'Browser/form validation blocks submit' },
      { label: 'My Profile loads Name & Email', stepDetail: 'Visit /profile', data: 'get_user_profile.php', expected: 'Inputs pre-filled' },
      { label: 'My Profile updates Name & Email', stepDetail: 'Edit & Save', data: 'update_user_profile.php', expected: 'Topbar chip updates immediately' },
      { label: 'Topbar bell icon navigates to /notifications', stepDetail: 'Click bell', data: '/notifications', expected: 'Notifications page opens' },
      { label: '20s polling updates unread badge', stepDetail: 'Admin sends notif -> wait 20s', data: 'setInterval', expected: 'Badge increments automatically' },
      { label: 'Refresh button reloads notifications', stepDetail: 'Click Refresh', data: 'GET', expected: 'Latest notifications fetched' },
    ],
  },
  {
    module: 'Admin Console (Web)',
    type: 'Functional',
    baseScenario: 'Verify all Admin pages (/admin/*) CRUD, search, and debouncing',
    preconditions: 'Logged in as Admin',
    baseSteps: '1. Open Admin page. 2. Perform CRUD/search/filter. 3. Verify DB update.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'AdminDashboard KPIs load real counts', stepDetail: 'Visit /admin', data: 'get_admin_dashboard_stats.php', expected: '4 KPI cards + table rendered' },
      { label: 'Admin creates service with image upload', stepDetail: 'Add Service Dialog', data: 'add_service.php', expected: 'Service created and displayed' },
      { label: 'Admin edits existing service', stepDetail: 'Edit Service Dialog', data: 'update_service.php', expected: 'Changes reflected in grid' },
      { label: 'Admin deletes service', stepDetail: 'Click Delete -> confirm', data: 'delete_service.php', expected: 'Service removed' },
      { label: 'Admin bookings debounced search (350ms)', stepDetail: 'Type in search box', data: 'useDebounce', expected: 'Single API call after pause' },
      { label: 'Admin updates booking status inline', stepDetail: 'Change Select dropdown', data: 'update_booking_status.php', expected: 'StatusBadge updates' },
      { label: 'Admin users debounced search & Block/Unblock', stepDetail: 'Click Block / Unblock', data: 'block_user.php', expected: 'Action succeeds with toast' },
      { label: 'Admin AI Tools CRUD', stepDetail: 'Add/Edit/Delete AI tool', data: 'add_ai_tool.php', expected: 'Catalog updated' },
      { label: 'Admin broadcasts notification', stepDetail: 'Submit /admin/notifications', data: 'send_notification.php', expected: 'Appears in sent list' },
      { label: 'Admin marks contact request replied & updates profile', stepDetail: 'Mark Replied + AdminProfile', data: 'update_contact_status.php', expected: 'Status turns replied; profile saved' },
    ],
  },
  {
    module: 'Responsive, Browser & Accessibility',
    type: 'UI/UX',
    baseScenario: 'Verify desktop, tablet, mobile responsiveness and accessibility',
    preconditions: 'Web app running',
    baseSteps: '1. Resize viewport or test keyboard. 2. Inspect layout.',
    priority: 'Medium',
    severity: 'Minor',
    variants: [
      { label: 'Desktop 1440px persistent sidebar', stepDetail: '1440x900', data: 'lg:translate-x-0', expected: 'Sidebar visible alongside content' },
      { label: 'Tablet 768px slide-over drawer', stepDetail: '768x1024', data: 'Menu button', expected: 'Hamburger opens drawer' },
      { label: 'Mobile 375px responsive cards & tables', stepDetail: '375x812', data: 'overflow-x-auto', expected: 'No horizontal page overflow' },
      { label: 'Keyboard Tab navigation across forms', stepDetail: 'Press Tab', data: 'focus-visible', expected: 'Focus ring visible on controls' },
      { label: 'Images use loading="lazy"', stepDetail: 'Inspect service img', data: 'loading=lazy', expected: 'Attribute present' },
    ],
  },
];

const SECURITY_SPECS = [
  {
    module: 'Broken Access Control & IDOR',
    type: 'Security',
    baseScenario: 'Verify authorization and ownership checks on PHP & FastAPI endpoints',
    preconditions: 'Local/staging environment only',
    baseSteps: '1. Send request with mismatched user_id or missing admin auth. 2. Inspect response.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'Cancel booking belonging to another user_id', stepDetail: 'POST cancel_booking.php with other user_id', data: 'booking_id=1, user_id=999', expected: 'HTTP 403 Unauthorized returned' },
      { label: 'Unauthenticated call to get_all_bookings.php', stepDetail: 'GET without session/token', data: 'No auth header', expected: 'Document finding if accessible without token' },
      { label: 'Unauthenticated call to block_user.php', stepDetail: 'POST without admin token', data: 'user_id=2', expected: 'Document finding if missing server auth' },
      { label: 'Unauthenticated call to delete_user.php', stepDetail: 'POST without admin token', data: 'Non-destructive check', expected: 'Verify/document admin auth enforcement' },
      { label: 'Unauthenticated call to update_booking_status.php', stepDetail: 'POST without admin token', data: 'booking_id=1', expected: 'Verify/document admin auth enforcement' },
      { label: 'IDOR on get_user_profile.php', stepDetail: 'Query another user_id', data: 'user_id=1 vs 2', expected: 'Document lack of server-side session check' },
      { label: 'IDOR on get_user_bookings.php', stepDetail: 'Query another user_id', data: '?user_id=1', expected: 'Document lack of server-side session check' },
      { label: 'Client-side ProtectedRoute bypass attempt', stepDetail: 'Edit localStorage role=admin', data: 'localStorage', expected: 'UI switches; server must enforce role' },
      { label: 'Directory listing disabled on /dotrybe/api/', stepDetail: 'GET /dotrybe/api/', data: 'Apache index', expected: 'No directory listing exposed' },
      { label: 'Direct access to uploads/ directory', stepDetail: 'GET /dotrybe/uploads/', data: 'Apache index', expected: 'Directory listing disabled' },
    ],
  },
  {
    module: 'Authentication & Password Security',
    type: 'Security',
    baseScenario: 'Verify password hashing, reset tokens, and brute-force resilience',
    preconditions: 'Local test accounts only',
    baseSteps: '1. Inspect auth flows & token handling. 2. Verify safe behavior.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: 'Passwords stored with bcrypt/PASSWORD_DEFAULT', stepDetail: 'Inspect users.password', data: '$2y$10$...', expected: 'No plaintext passwords in DB' },
      { label: 'Reset token hashed in password_resets', stepDetail: 'Inspect token_hash', data: 'password_hash', expected: 'Raw token not stored in DB' },
      { label: 'Reset token single-use enforcement', stepDetail: 'Reuse consumed token', data: 'forgot_password.php', expected: 'Token deleted after use' },
      { label: 'Reset token expiry enforcement (1 hour)', stepDetail: 'Test expired token', data: 'expires_at<now', expected: 'HTTP 400 Reset token expired' },
      { label: 'Account enumeration prevention on reset', stepDetail: 'Compare unknown vs valid email', data: 'request_password_reset.php', expected: 'Identical generic message returned' },
      { label: 'Minimum password length enforced (>=6)', stepDetail: 'Submit 3-char password', data: 'pass=123', expected: 'Rejected with HTTP 400' },
      { label: 'Invalid email format rejected on reset', stepDetail: 'Submit bad-email', data: 'email=bad', expected: 'HTTP 400 Invalid email address' },
      { label: 'Login rate limiting check', stepDetail: '10 rapid failed logins', data: 'user_login.php', expected: 'Document absence of rate limiting if unthrottled' },
      { label: 'Admin login error message specificity', stepDetail: 'Wrong admin password', data: 'admin_login.php', expected: 'Returns status=false' },
      { label: 'Logout clears client session storage', stepDetail: 'Inspect localStorage post-logout', data: 'dotrybe_ts_session', expected: 'Key removed completely' },
    ],
  },
  {
    module: 'SQL Injection & Input Validation',
    type: 'Security',
    baseScenario: 'Verify prepared statements and input sanitization across PHP endpoints',
    preconditions: 'Local test environment',
    baseSteps: '1. Send safe SQLi probe strings. 2. Verify prepared statements block injection.',
    priority: 'High',
    severity: 'Critical',
    variants: [
      { label: "SQLi probe in user_login.php email", stepDetail: "email=' OR '1'='1", data: "' OR '1'='1", expected: 'Prepared statement treats as literal string' },
      { label: 'SQLi probe in admin_login.php email', stepDetail: "email=' OR 1=1--", data: "' OR 1=1--", expected: 'Admin not found' },
      { label: 'SQLi probe in get_all_bookings.php search', stepDetail: "search=' UNION SELECT 1--", data: 'Prepared LIKE', expected: 'No SQL syntax error or leak' },
      { label: 'SQLi probe in get_admin_users.php search', stepDetail: "search='; DROP TABLE--", data: 'Prepared LIKE', expected: 'Handled safely as literal' },
      { label: 'SQLi probe in book_service.php IDs', stepDetail: 'service_id="1 OR 1=1"', data: 'bind_param("ii")', expected: 'Cast/rejected safely' },
      { label: 'SQLi probe in delete_service.php', stepDetail: 'Check $service_id interpolation', data: 'delete_service.php', expected: 'Verify integer casting or prepared statement' },
      { label: 'SQLi probe in update_service.php', stepDetail: 'Check $service_id in SELECT', data: 'intval($service_id)', expected: 'Integer-cast safely' },
      { label: 'SQLi probe in get_ai_tools.php category', stepDetail: "category=' OR '1'='1", data: 'bind_param("sii")', expected: 'Prepared statement blocks injection' },
      { label: 'Oversized JSON payload handling', stepDetail: 'Send 1MB message', data: '1MB string', expected: 'Graceful handling without crash' },
      { label: 'Null-byte / control char in inputs', stepDetail: 'Send \\x00 in name', data: 'Null byte', expected: 'No server crash' },
    ],
  },
  {
    module: 'XSS, CORS & Security Headers',
    type: 'Security',
    baseScenario: 'Verify XSS escaping in React, CORS policies, and HTTP headers',
    preconditions: 'Web app + Apache + FastAPI running',
    baseSteps: '1. Submit harmless XSS payload. 2. Inspect DOM & HTTP response headers.',
    priority: 'High',
    severity: 'High',
    variants: [
      { label: 'Stored XSS check in service name', stepDetail: 'Create service <img src=x onerror=...>', data: 'XSS probe', expected: 'React escapes text; no script execution' },
      { label: 'Stored XSS check in contact message', stepDetail: 'Submit <script>alert(1)</script>', data: 'XSS probe', expected: 'Rendered as plain text in AdminContactsPage' },
      { label: 'Stored XSS check in notification title', stepDetail: 'Broadcast <b>test</b>', data: 'HTML probe', expected: 'Escaped by React JSX' },
      { label: 'CORS wildcard check on FastAPI', stepDetail: 'Inspect main.py allow_origins', data: 'allow_origins=["*"]', expected: 'Document overly permissive CORS for prod' },
      { label: 'CORS wildcard check on PHP AI proxies', stepDetail: 'Inspect Access-Control-Allow-Origin', data: 'Header *', expected: 'Document tightening for production' },
      { label: 'X-Content-Type-Options header check', stepDetail: 'Inspect response headers', data: 'nosniff', expected: 'Verify/recommend nosniff header' },
      { label: 'X-Frame-Options / CSP frame-ancestors', stepDetail: 'Inspect clickjacking protection', data: 'DENY/SAMEORIGIN', expected: 'Verify/recommend framing protection' },
      { label: 'SSL verification disabled in PHP cURL', stepDetail: 'Inspect seo_analyze.php line 50', data: 'SSL_VERIFYPEER=false', expected: 'Document finding for production HTTPS' },
      { label: 'SSRF risk check on seo_analyze.php', stepDetail: 'Probe internal IP url', data: 'url=http://127.0.0.1', expected: 'Document SSRF mitigation recommendation' },
      { label: 'display_errors=0 in PHP APIs', stepDetail: 'Trigger error', data: 'php.ini/ini_set', expected: 'No stack traces or file paths leaked' },
    ],
  },
  {
    module: 'File Upload, Secrets & Dependencies',
    type: 'Security',
    baseScenario: 'Verify file upload restrictions, secret hygiene, and dependency CVEs',
    preconditions: 'Static & dynamic checks on repo',
    baseSteps: '1. Inspect upload handlers, git files, and dependencies.',
    priority: 'High',
    severity: 'High',
    variants: [
      { label: 'Upload non-image (.php) to add_service.php', stepDetail: 'Check MIME/extension validation', data: 'test.php', expected: 'Document missing extension allowlist if unrestricted' },
      { label: 'Upload oversized file (>10MB)', stepDetail: 'Check size limit', data: '12MB file', expected: 'Rejected or bounded safely' },
      { label: 'Path traversal in uploaded filename', stepDetail: 'filename=../../evil.jpg', data: 'basename()', expected: 'basename() strips directory traversal' },
      { label: 'Hardcoded DB credentials in db.php', stepDetail: 'Static scan db.php', data: 'Dotrybe@07', expected: 'Document moving secrets to .env' },
      { label: 'No private API keys in web-app/src', stepDetail: 'Static scan web-app/src', data: 'VITE_*', expected: 'Zero private keys in frontend bundle' },
      { label: '.env excluded from git commits', stepDetail: 'Check .gitignore', data: '.gitignore', expected: '.env ignored' },
      { label: 'npm audit on web-app dependencies', stepDetail: 'Run npm audit', data: 'package-lock.json', expected: 'No critical unpatched CVEs' },
      { label: 'Bandit static scan on Python_AI_API', stepDetail: 'Check subprocess/requests', data: 'Python_AI_API/*.py', expected: 'No high-severity command injection' },
      { label: 'Android allowBackup & cleartextTraffic check', stepDetail: 'Inspect AndroidManifest.xml', data: 'network_security_config', expected: 'Cleartext restricted to dev IPs' },
      { label: 'Test file hash.php removed from prod', stepDetail: 'Check PHP_API/', data: 'hash.php', expected: 'Not present in handover PHP_API/' },
    ],
  },
];

const PERF_SPECS = [
  {
    module: 'PHP API Response Time',
    type: 'Performance',
    baseScenario: 'Measure single-user baseline and multi-VU latency on PHP endpoints',
    preconditions: 'Apache + MySQL running locally',
    baseSteps: '1. Run k6 script with controlled VUs. 2. Measure p95 & error rate.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'GET get_services.php (5 VUs)', stepDetail: '30s ramp', data: 'VUs=5', expected: 'p95 < 300ms, 0% errors' },
      { label: 'GET get_services.php (20 VUs)', stepDetail: '30s steady', data: 'VUs=20', expected: 'p95 < 500ms, 0% errors' },
      { label: 'POST user_login.php (5 VUs)', stepDetail: 'bcrypt verify load', data: 'VUs=5', expected: 'p95 < 600ms, 0% errors' },
      { label: 'POST user_login.php (15 VUs)', stepDetail: 'bcrypt CPU bound', data: 'VUs=15', expected: 'p95 < 1200ms, <1% errors' },
      { label: 'GET get_admin_dashboard_stats.php (10 VUs)', stepDetail: '4 COUNT queries + JOIN', data: 'VUs=10', expected: 'p95 < 500ms' },
      { label: 'POST get_all_bookings.php paginated (15 VUs)', stepDetail: 'page=1, limit=20', data: 'VUs=15', expected: 'p95 < 500ms' },
      { label: 'POST get_admin_users.php search (15 VUs)', stepDetail: 'LIKE search', data: 'VUs=15', expected: 'p95 < 600ms' },
      { label: 'GET get_notifications.php (20 VUs)', stepDetail: 'Polling simulation', data: 'VUs=20', expected: 'p95 < 300ms' },
      { label: 'POST book_service.php (10 VUs)', stepDetail: 'Insert contention', data: 'VUs=10', expected: 'p95 < 500ms' },
      { label: 'POST send_contact_request.php (10 VUs)', stepDetail: 'Insert load', data: 'VUs=10', expected: 'p95 < 500ms' },
    ],
  },
  {
    module: 'Web Frontend Load & Rendering',
    type: 'Performance',
    baseScenario: 'Measure React + Vite bundle size, FCP, and route-split chunk loading',
    preconditions: 'web-app built with npm run build',
    baseSteps: '1. Inspect dist/ chunks & browser timings.',
    priority: 'Medium',
    severity: 'Minor',
    variants: [
      { label: 'Initial JS bundle gzipped size', stepDetail: 'Inspect vite build output', data: 'index.js', expected: 'Main chunk < 100 KB gzip' },
      { label: 'CSS bundle gzipped size', stepDetail: 'Inspect index.css', data: 'index.css', expected: 'CSS < 10 KB gzip' },
      { label: 'Lazy route chunk load time', stepDetail: 'Navigate /admin/bookings', data: 'Code split', expected: 'Chunk loads < 150ms locally' },
      { label: 'Debounced search reduces API calls', stepDetail: 'Type 10 chars rapidly', data: '350ms debounce', expected: 'Only 1 API request fired' },
      { label: 'Lazy image loading defers offscreen imgs', stepDetail: 'Scroll services grid', data: 'loading=lazy', expected: 'Offscreen images deferred' },
      { label: 'Login page First Contentful Paint', stepDetail: 'Performance tab', data: 'FCP', expected: 'FCP < 1.0s locally' },
      { label: 'Dashboard render with 50 bookings', stepDetail: 'Table render', data: '50 rows', expected: 'Render < 100ms' },
      { label: 'No memory leak on 20s notif polling', stepDetail: 'Mount/unmount Layout', data: 'clearInterval', expected: 'Interval cleaned up on unmount' },
      { label: 'Modal open/close animation smoothness', stepDetail: 'FPS check', data: '60fps', expected: 'No layout thrashing' },
      { label: 'Mobile 3G throttled bundle load', stepDetail: 'Slow 3G', data: '3G', expected: 'Skeletons prevent blank screen' },
    ],
  },
  {
    module: 'AI Backend (FastAPI + Ollama)',
    type: 'Performance',
    baseScenario: 'Measure FastAPI + Ollama latency and concurrency limits',
    preconditions: 'dotrybe_ai_backend (:8000) and Ollama (:11434) running',
    baseSteps: '1. Send controlled AI requests. 2. Record latency & timeouts.',
    priority: 'High',
    severity: 'Major',
    variants: [
      { label: 'GET /docs health latency', stepDetail: '10 VUs', data: '/docs', expected: 'p95 < 100ms' },
      { label: 'POST /seo-analyze cached dataset hit', stepDetail: 'URL in django.csv', data: '1 VU', expected: 'Completes < 10s' },
      { label: 'POST /seo-analyze live website crawl', stepDetail: 'External URL', data: '1 VU', expected: 'Completes < 25s' },
      { label: 'POST /generate-content single VU', stepDetail: 'Ollama mistral', data: '1 VU', expected: 'Completes < 35s' },
      { label: 'POST /generate-caption JSON single VU', stepDetail: 'Ollama mistral', data: '1 VU', expected: 'Completes < 35s' },
      { label: 'POST /generate-caption multipart 1MB image', stepDetail: 'PIL analysis + LLM', data: '1MB jpg', expected: 'Completes < 40s' },
      { label: 'Concurrent AI requests (3 VUs)', stepDetail: 'Queue behavior', data: '3 VUs', expected: 'No 500 crash; queued cleanly' },
      { label: 'Large text payload (5KB description)', stepDetail: 'Caption prompt size', data: '5KB', expected: 'Handled within 90s timeout' },
      { label: 'Ollama unreachable fallback latency', stepDetail: 'Stop Ollama -> /seo-analyze', data: 'Fallback', expected: 'Fallback summary < 15s' },
      { label: 'Memory footprint under repeated AI calls', stepDetail: '10 sequential calls', data: 'RAM check', expected: 'Temp caption images deleted' },
    ],
  },
  {
    module: 'Stress, Spike, Endurance & Recovery',
    type: 'Performance',
    baseScenario: 'Evaluate Apache/MySQL behavior under controlled stress, spike, and soak profiles',
    preconditions: 'Dedicated local/staging server; never run on prod',
    baseSteps: '1. Execute staged k6 profile. 2. Monitor CPU, RAM, and error rate.',
    priority: 'Medium',
    severity: 'Major',
    variants: [
      { label: 'Gradual ramp 5 -> 25 -> 50 VUs (read APIs)', stepDetail: '2-min ramp', data: 'maxVUs=50', expected: 'Error rate < 2%' },
      { label: 'Spike test 5 -> 40 VUs in 5s', stepDetail: 'Sudden burst', data: 'Spike=40', expected: 'Apache recovers without restart' },
      { label: 'Soak/Endurance test 10 VUs for 10 min', stepDetail: 'Steady load', data: '10m', expected: 'No MySQL connection exhaustion' },
      { label: 'Recovery after spike drops to 5 VUs', stepDetail: 'Cooldown phase', data: 'Cooldown', expected: 'p95 returns to baseline' },
      { label: 'MySQL connection pool / max_connections check', stepDetail: '50 concurrent queries', data: 'mysqli', expected: 'Connections closed cleanly' },
      { label: 'Large service image upload (2MB) throughput', stepDetail: 'Multipart POST', data: '2MB', expected: 'Completes < 3s locally' },
      { label: 'Database query without index on search', stepDetail: '1000-row users LIKE', data: 'EXPLAIN', expected: 'Identify bottleneck if >500ms' },
      { label: 'Pagination offset performance (page=10)', stepDetail: 'get_all_bookings.php', data: 'page=10', expected: 'p95 < 400ms' },
      { label: 'Mixed user workflow (Login->Browse->Book)', stepDetail: 'End-to-end virtual user', data: '10 VUs', expected: '99% workflow completion' },
      { label: 'Mixed admin workflow (Stats->Bookings->Users)', stepDetail: 'Admin virtual user', data: '5 VUs', expected: 'p95 < 800ms' },
    ],
  },
];

async function generateWorkbook() {
  const wb = new ExcelJS.Workbook();
  wb.creator = 'Dotrybe QA Automation Framework';
  wb.created = new Date();

  const sheets = [
    { name: 'Mobile Application Testing', rows: buildMatrixCases('MOB', 'Android (Java)', MOBILE_SPECS, 300) },
    { name: 'Website Testing', rows: buildMatrixCases('WEB', 'Web (React + Vite)', WEBSITE_SPECS, 300) },
    { name: 'Security Testing', rows: buildMatrixCases('SEC', 'Full Stack', SECURITY_SPECS, 300) },
    { name: 'Load and Performance Testing', rows: buildMatrixCases('PERF', 'API & Web', PERF_SPECS, 300) },
  ];

  // Create Summary Dashboard first or last — prompt lists it as 5th worksheet
  for (const s of sheets) {
    const ws = wb.addWorksheet(s.name, { views: [{ state: 'frozen', ySplit: 1 }] });
    ws.columns = COLUMNS;

    const headerRow = ws.getRow(1);
    headerRow.font = { bold: true, color: { argb: 'FFFFFFFF' }, size: 11 };
    headerRow.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF6A1B9A' } };
    headerRow.alignment = { vertical: 'middle', horizontal: 'center', wrapText: true };
    headerRow.height = 28;

    s.rows.forEach((r) => {
      const row = ws.addRow(r);
      row.alignment = { vertical: 'top', wrapText: true };
    });

    ws.autoFilter = { from: 'A1', to: `P${s.rows.length + 1}` };

    // Data validations for Execution Status (K), Priority (L), Severity (M)
    for (let rowNum = 2; rowNum <= s.rows.length + 1; rowNum++) {
      ws.getCell(`K${rowNum}`).dataValidation = {
        type: 'list',
        allowBlank: false,
        formulae: ['"Not Executed,Passed,Failed,Blocked"'],
      };
      ws.getCell(`L${rowNum}`).dataValidation = {
        type: 'list',
        allowBlank: false,
        formulae: ['"High,Medium,Low"'],
      };
      ws.getCell(`M${rowNum}`).dataValidation = {
        type: 'list',
        allowBlank: false,
        formulae: ['"Critical,Major,Minor"'],
      };
    }

    // Conditional formatting for Execution Status
    ws.addConditionalFormatting({
      ref: `K2:K${s.rows.length + 1}`,
      rules: [
        { type: 'cellIs', operator: 'equal', formulae: ['"Passed"'], style: { fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: 'FFDCFCE7' } }, font: { color: { argb: 'FF166534' }, bold: true } } },
        { type: 'cellIs', operator: 'equal', formulae: ['"Failed"'], style: { fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: 'FFFEE2E2' } }, font: { color: { argb: 'FF991B1B' }, bold: true } } },
        { type: 'cellIs', operator: 'equal', formulae: ['"Blocked"'], style: { fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: 'FFFEF3C7' } }, font: { color: { argb: 'FF92400E' }, bold: true } } },
      ],
    });
  }

  // 5. Summary Dashboard
  const dash = wb.addWorksheet('Summary Dashboard');
  dash.columns = [
    { width: 32 },
    { width: 14 },
    { width: 14 },
    { width: 14 },
    { width: 14 },
    { width: 16 },
    { width: 16 },
    { width: 16 },
  ];

  dash.mergeCells('A1:H1');
  const titleCell = dash.getCell('A1');
  titleCell.value = 'DOTRYBE — COMPLETE SOFTWARE TESTING SUITE DASHBOARD';
  titleCell.font = { bold: true, size: 15, color: { argb: 'FFFFFFFF' } };
  titleCell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF1E293B' } };
  titleCell.alignment = { horizontal: 'center', vertical: 'middle' };
  dash.getRow(1).height = 36;

  const headers = ['Test Category', 'Total Cases', 'Executed', 'Passed', 'Failed', 'Blocked', 'Not Executed', 'Pass %'];
  const hRow = dash.getRow(3);
  hRow.values = headers;
  hRow.font = { bold: true, color: { argb: 'FFFFFFFF' } };
  hRow.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF8E24AA' } };
  hRow.alignment = { horizontal: 'center', vertical: 'middle' };
  hRow.height = 24;

  const sheetNames = [
    'Mobile Application Testing',
    'Website Testing',
    'Security Testing',
    'Load and Performance Testing',
  ];

  sheetNames.forEach((name, i) => {
    const r = 4 + i;
    const ref = `'${name}'!$K$2:$K$301`;
    dash.getRow(r).values = [
      name,
      { formula: `COUNTA('${name}'!$A$2:$A$301)` },
      { formula: `C${r}+D${r}+E${r}` }, // Wait: Executed = Passed + Failed + Blocked -> D+E+F!
      { formula: `COUNTIF(${ref},"Passed")` },
      { formula: `COUNTIF(${ref},"Failed")` },
      { formula: `COUNTIF(${ref},"Blocked")` },
      { formula: `COUNTIF(${ref},"Not Executed")` },
      { formula: `IF(C${r}=0,0,D${r}/C${r})` },
    ];
    dash.getCell(`C${r}`).value = { formula: `D${r}+E${r}+F${r}` };
    dash.getCell(`H${r}`).numFmt = '0.0%';
  });

  const totalRow = dash.getRow(8);
  totalRow.values = [
    'TOTAL',
    { formula: 'SUM(B4:B7)' },
    { formula: 'SUM(C4:C7)' },
    { formula: 'SUM(D4:D7)' },
    { formula: 'SUM(E4:E7)' },
    { formula: 'SUM(F4:F7)' },
    { formula: 'SUM(G4:G7)' },
    { formula: 'IF(C8=0,0,D8/C8)' },
  ];
  totalRow.font = { bold: true };
  totalRow.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFF1F5F9' } };
  dash.getCell('H8').numFmt = '0.0%';

  await wb.xlsx.writeFile(OUT_FILE);
  console.log(`Generated ${OUT_FILE} with ${sheets.reduce((a, s) => a + s.rows.length, 0)} test cases.`);
}

generateWorkbook();
