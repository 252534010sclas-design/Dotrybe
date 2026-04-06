package com.example.dotrybe;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.graphics.Rect;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private boolean isAdminMode = false;
    private TextView userLoginTab;
    private TextView adminLoginTab;
    private android.widget.Switch adminToggle;
    private View tabIndicator;
    private View tabLayoutContainer;
    private int indicatorWidth = 0;
    private TextView forgotPasswordText;
    private LinearLayout signupSection;
    private TextView passwordLabel;
    private View passwordField;
    private EditText emailInput, passwordInput;
    private OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // Ensure activity adjusts layout when soft keyboard appears
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI references
        userLoginTab = findViewById(R.id.textViewUserLogin);
        adminLoginTab = findViewById(R.id.textViewAdminLogin);
        adminToggle = findViewById(R.id.switchAdminToggle);
        tabIndicator = findViewById(R.id.tabIndicator);
        tabLayoutContainer = findViewById(R.id.tabLayout);
        forgotPasswordText = findViewById(R.id.textViewForgotPassword);
        signupSection = findViewById(R.id.signupSection);
        passwordLabel = findViewById(R.id.textViewPasswordLabel);
        passwordField = findViewById(R.id.editTextPassword);
        emailInput = findViewById(R.id.editTextEmail);
        passwordInput = findViewById(R.id.editTextPassword);

        // Ensure password field is scrolled into view when keyboard opens
        androidx.core.widget.NestedScrollView mainScroll = findViewById(R.id.mainScroll);
        View rootView = findViewById(android.R.id.content);
        if (mainScroll != null && passwordInput != null && rootView != null) {
            // Basic focus click handler to request focus and attempt scroll
            passwordInput.setOnClickListener(v -> {
                passwordInput.requestFocus();
                mainScroll.post(() -> mainScroll.smoothScrollTo(0, passwordInput.getTop()));
            });

            // Add a short delayed scroll when the field gains focus (handles keyboards that animate in)
            passwordInput.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    mainScroll.postDelayed(() -> mainScroll.smoothScrollTo(0, passwordInput.getTop()), 250);
                }
            });

            // Listen for layout changes (keyboard show/hide) and adjust scroll
            rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                private int lastVisibleHeight = 0;

                @Override
                public void onGlobalLayout() {
                    Rect r = new Rect();
                    rootView.getWindowVisibleDisplayFrame(r);
                    int screenHeight = rootView.getRootView().getHeight();
                    int visibleHeight = r.bottom;
                    int keypadHeight = screenHeight - visibleHeight;

                    // if keyboard is probably showing (more than 15% of screen)
                    if (keypadHeight > screenHeight * 0.15) {
                        View focused = getCurrentFocus();
                        if (focused != null) {
                            int[] coords = new int[2];
                            focused.getLocationOnScreen(coords);
                            int focusedBottom = coords[1] + focused.getHeight();
                            if (focusedBottom > visibleHeight) {
                                int scrollBy = focusedBottom - visibleHeight + (int) (20 * getResources().getDisplayMetrics().density);
                                mainScroll.post(() -> mainScroll.smoothScrollBy(0, scrollBy));
                            }
                        }
                    } else if (lastVisibleHeight != 0 && visibleHeight > lastVisibleHeight) {
                        // keyboard hidden: optionally scroll back a bit
                        mainScroll.post(() -> mainScroll.smoothScrollTo(0, 0));
                    }

                    lastVisibleHeight = visibleHeight;
                }
            });
        }

        TextView signUpText = findViewById(R.id.textViewSignUp);
        signUpText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });

        // Calculate indicator size once layout has been measured
        if (tabLayoutContainer != null && tabIndicator != null) {
            tabLayoutContainer.post(new Runnable() {
                @Override
                public void run() {
                    indicatorWidth = tabLayoutContainer.getWidth() / 2; // two tabs
                    tabIndicator.getLayoutParams().width = indicatorWidth;
                    tabIndicator.requestLayout();
                    // position at current tab
                    tabIndicator.setTranslationX(isAdminMode ? indicatorWidth : 0);
                }
            });
        }

        if (userLoginTab != null) {
            userLoginTab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    isAdminMode = false;
                    updateTabUI();
                }
            });
        }

        if (adminLoginTab != null) {
            adminLoginTab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    isAdminMode = true;
                    updateTabUI();
                }
            });
        }

        View loginBtn = findViewById(R.id.buttonLogin);
        if (loginBtn != null) {
            loginBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    performLogin();
                }
            });
        }

        // Wire forgot password link
        if (forgotPasswordText != null) {
            forgotPasswordText.setOnClickListener(v -> {
                if (!isAdminMode) { // only for user mode
                    startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class));
                }
            });
        }

        // Ensure UI reflects initial tab selection
        updateTabUI();
    }

    private void updateTabUI() {
        if (isAdminMode) {
            // Admin mode: bold admin tab, hide forgot password and signup
            if (userLoginTab != null) {
                userLoginTab.setTextColor(getResources().getColor(android.R.color.darker_gray));
                userLoginTab.setTypeface(null, android.graphics.Typeface.NORMAL);
            }
            if (adminLoginTab != null) {
                adminLoginTab.setTextColor(getResources().getColor(android.R.color.black));
                adminLoginTab.setTypeface(null, android.graphics.Typeface.BOLD);
            }
            if (adminToggle != null) {
                adminToggle.setVisibility(View.VISIBLE);
            }
            if (forgotPasswordText != null) {
                forgotPasswordText.setVisibility(View.GONE);
            }
            if (signupSection != null) {
                signupSection.setVisibility(View.GONE);
            }
            // Keep password field and label visible in admin mode
            // animate indicator to right
            if (tabIndicator != null && indicatorWidth > 0) {
                tabIndicator.animate().translationX(indicatorWidth).setDuration(180).start();
            }
        } else {
            // User mode: bold user tab, show forgot password and signup
            if (userLoginTab != null) {
                userLoginTab.setTextColor(getResources().getColor(android.R.color.black));
                userLoginTab.setTypeface(null, android.graphics.Typeface.BOLD);
            }
            if (adminLoginTab != null) {
                adminLoginTab.setTextColor(getResources().getColor(android.R.color.darker_gray));
                adminLoginTab.setTypeface(null, android.graphics.Typeface.NORMAL);
            }
            if (adminToggle != null) {
                adminToggle.setVisibility(View.GONE);
                adminToggle.setChecked(false);
            }
            if (forgotPasswordText != null) {
                forgotPasswordText.setVisibility(View.VISIBLE);
            }
            if (signupSection != null) {
                signupSection.setVisibility(View.VISIBLE);
            }
            if (passwordLabel != null) {
                passwordLabel.setVisibility(View.VISIBLE);
            }
            if (passwordField != null) {
                passwordField.setVisibility(View.VISIBLE);
            }
            // animate indicator to left
            if (tabIndicator != null && indicatorWidth > 0) {
                tabIndicator.animate().translationX(0).setDuration(180).start();
            }
        }
    }

    private void performLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String url = isAdminMode ? ApiConstants.ADMIN_LOGIN_URL : ApiConstants.USER_LOGIN_URL;
        
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", password);
            
            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .build();
            
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this, "Network error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String resp = response.body() != null ? response.body().string() : "";
                    runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(resp);
                            boolean status = obj.optBoolean("status", false);
                            String message = obj.optString("message", "No message");
                            
                            if (status) {
                                // Save login info
                                SharedPreferences prefs = getSharedPreferences(ApiConstants.PREF_NAME, MODE_PRIVATE);
                                SharedPreferences.Editor editor = prefs.edit();
                                editor.putBoolean(ApiConstants.PREF_IS_LOGGED_IN, true);
                                editor.putString(ApiConstants.PREF_USER_EMAIL, email);
                                editor.putString(ApiConstants.PREF_USER_ROLE, isAdminMode ? ApiConstants.ROLE_ADMIN : ApiConstants.ROLE_USER);
                                
                                // Save user/admin ID and name from server response when available
                                JSONObject userObj = obj.optJSONObject("user");
                                JSONObject adminObj = obj.optJSONObject("admin");
                                if (userObj != null) {
                                    editor.putInt(ApiConstants.PREF_USER_ID, userObj.optInt("id", 0));
                                    editor.putString(ApiConstants.PREF_USER_NAME, userObj.optString("name", ""));
                                } else if (adminObj != null) {
                                    editor.putInt(ApiConstants.PREF_USER_ID, adminObj.optInt("id", 0));
                                    editor.putString(ApiConstants.PREF_USER_NAME, adminObj.optString("name", ""));
                                }
                                
                                editor.apply();
                                
                                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                                
                                // Clear login fields
                                emailInput.setText("");
                                passwordInput.setText("");
                                
                                // Navigate to appropriate dashboard
                                Intent intent = isAdminMode ?
                                        new Intent(MainActivity.this, AdminDashboardActivity.class) :
                                        new Intent(MainActivity.this, UserDashboardActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception ex) {
                            Toast.makeText(MainActivity.this, "Invalid server response: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error building request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
