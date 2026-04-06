package com.example.dotrybe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.graphics.Rect;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SignUpActivity extends AppCompatActivity {
    private EditText nameInput, emailInput, passwordInput;
    private Button signUpButton;
    private OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Setup toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(android.R.drawable.ic_menu_close_clear_cancel);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // Initialize inputs
        nameInput = findViewById(R.id.editTextName);
        emailInput = findViewById(R.id.editTextEmail);
        passwordInput = findViewById(R.id.editTextPassword);
        signUpButton = findViewById(R.id.buttonSignUp);

        // Scroll sign-up form when password gains focus so keyboard doesn't hide the field
        androidx.core.widget.NestedScrollView signupScroll = findViewById(R.id.signupScroll);
        View rootView = findViewById(android.R.id.content);
        if (signupScroll != null && passwordInput != null && rootView != null) {
            passwordInput.setOnClickListener(v -> {
                passwordInput.requestFocus();
                signupScroll.post(() -> signupScroll.smoothScrollTo(0, passwordInput.getTop()));
            });

            // Delayed scroll on focus to handle keyboard animation
            passwordInput.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    signupScroll.postDelayed(() -> signupScroll.smoothScrollTo(0, passwordInput.getTop()), 250);
                }
            });

            rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                private int lastVisible = 0;

                @Override
                public void onGlobalLayout() {
                    Rect r = new Rect();
                    rootView.getWindowVisibleDisplayFrame(r);
                    int screenHeight = rootView.getRootView().getHeight();
                    int keypadHeight = screenHeight - r.bottom;
                    if (keypadHeight > screenHeight * 0.15) {
                        View focused = getCurrentFocus();
                        if (focused != null) {
                            int[] coords = new int[2];
                            focused.getLocationOnScreen(coords);
                            int focusedBottom = coords[1] + focused.getHeight();
                            if (focusedBottom > r.bottom) {
                                int scrollBy = focusedBottom - r.bottom + (int) (20 * getResources().getDisplayMetrics().density);
                                signupScroll.post(() -> signupScroll.smoothScrollBy(0, scrollBy));
                            }
                        }
                    } else if (lastVisible != 0 && r.bottom > lastVisible) {
                        signupScroll.post(() -> signupScroll.smoothScrollTo(0, 0));
                    }
                    lastVisible = r.bottom;
                }
            });
        }

        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performSignUp();
            }
        });

        // Wire up "Already have an account? Login" link
        TextView loginLink = findViewById(R.id.textViewLogin);
        if (loginLink != null) {
            loginLink.setOnClickListener(v -> finish());
        }
    }

    private void performSignUp() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(SignUpActivity.this, "All fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(SignUpActivity.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        sendSignUpRequest(name, email, password);
    }

    private void sendSignUpRequest(String name, String email, String password) {
        try {
            JSONObject json = new JSONObject();
            json.put("name", name);
            json.put("email", email);
            json.put("password", password);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(ApiConstants.SIGNUP_URL)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(SignUpActivity.this, "Network error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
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

                            Toast.makeText(SignUpActivity.this, message, Toast.LENGTH_LONG).show();

                            if (status) {
                                // Sign up successful, go back to login
                                finish();
                            }
                        } catch (Exception ex) {
                            Toast.makeText(SignUpActivity.this, "Invalid server response: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error building request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
