package com.example.dotrybe;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

public class ForgotPasswordActivity extends AppCompatActivity {
    private EditText emailInput, tokenInput, newPasswordInput, confirmPasswordInput;
    private Button sendResetBtn;
    private OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(android.R.drawable.ic_menu_close_clear_cancel);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        emailInput = findViewById(R.id.emailInput);
        tokenInput = findViewById(R.id.tokenInput);
        newPasswordInput = findViewById(R.id.newPasswordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        sendResetBtn = findViewById(R.id.sendResetBtn);

        sendResetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailInput.getText().toString().trim();
                String token = tokenInput.getText().toString().trim();
                String newPass = newPasswordInput.getText().toString();
                String confirm = confirmPasswordInput.getText().toString();

                if (email.isEmpty()) {
                    Toast.makeText(ForgotPasswordActivity.this, "Email is required", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (token.isEmpty()) {
                    // Request a reset token to be sent to user's email
                    requestPasswordReset(email);
                    return;
                }

                // If token provided, validate new password fields
                if (newPass.isEmpty() || confirm.isEmpty()) {
                    Toast.makeText(ForgotPasswordActivity.this, "Enter and confirm new password", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!newPass.equals(confirm)) {
                    Toast.makeText(ForgotPasswordActivity.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (newPass.length() < 6) {
                    Toast.makeText(ForgotPasswordActivity.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }
                resetPasswordWithToken(email, newPass, token);
            }
        });
    }

    private void requestPasswordReset(String email) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(ApiConstants.REQUEST_PASSWORD_RESET_URL)
                    .post(body)
                    .build();

            runOnUiThread(() -> {
                sendResetBtn.setEnabled(false);
                sendResetBtn.setAlpha(0.6f);
            });

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        sendResetBtn.setEnabled(true);
                        sendResetBtn.setAlpha(1f);
                        Toast.makeText(ForgotPasswordActivity.this, "Network error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String resp = response.body() != null ? response.body().string() : "";
                    runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(resp);
                            String message = obj.optString("message", "If an account exists, a reset link was sent.");
                            Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_LONG).show();
                            sendResetBtn.setEnabled(true);
                            sendResetBtn.setAlpha(1f);
                        } catch (Exception ex) {
                            sendResetBtn.setEnabled(true);
                            sendResetBtn.setAlpha(1f);
                            Toast.makeText(ForgotPasswordActivity.this, "Invalid server response: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error building request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void resetPasswordWithToken(String email, String newPass, String token) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("new_password", newPass);
            json.put("token", token);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(ApiConstants.FORGOT_PASSWORD_URL)
                    .post(body)
                    .build();

            runOnUiThread(() -> {
                sendResetBtn.setEnabled(false);
                sendResetBtn.setAlpha(0.6f);
            });

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        sendResetBtn.setEnabled(true);
                        sendResetBtn.setAlpha(1f);
                        Toast.makeText(ForgotPasswordActivity.this, "Network error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String resp = response.body() != null ? response.body().string() : "";
                    runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(resp);
                            boolean status = obj.optBoolean("status", false);
                            String message = obj.optString("message", "No message");
                            Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_LONG).show();
                            // re-enable button
                            sendResetBtn.setEnabled(true);
                            sendResetBtn.setAlpha(1f);
                            if (status) {
                                // Password reset successful, go back to login
                                finish();
                            }
                        } catch (Exception ex) {
                            sendResetBtn.setEnabled(true);
                            sendResetBtn.setAlpha(1f);
                            Toast.makeText(ForgotPasswordActivity.this, "Invalid server response: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error building request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void sendResetRequest(String email, String newPass) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("new_password", newPass);
            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(ApiConstants.FORGOT_PASSWORD_URL)
                    .post(body)
                    .build();

            // disable button to prevent duplicate requests
            runOnUiThread(() -> {
                sendResetBtn.setEnabled(false);
                sendResetBtn.setAlpha(0.6f);
            });

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> {
                        sendResetBtn.setEnabled(true);
                        sendResetBtn.setAlpha(1f);
                        Toast.makeText(ForgotPasswordActivity.this, "Network error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String resp = response.body() != null ? response.body().string() : "";
                    runOnUiThread(() -> {
                        try {
                            JSONObject obj = new JSONObject(resp);
                            boolean status = obj.optBoolean("status", false);
                            String message = obj.optString("message", "No message");
                            Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_LONG).show();
                            // re-enable button
                            sendResetBtn.setEnabled(true);
                            sendResetBtn.setAlpha(1f);
                            if (status) {
                                // Password reset successful, go back to login
                                finish();
                            }
                        } catch (Exception ex) {
                            sendResetBtn.setEnabled(true);
                            sendResetBtn.setAlpha(1f);
                            Toast.makeText(ForgotPasswordActivity.this, "Invalid server response: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error building request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
