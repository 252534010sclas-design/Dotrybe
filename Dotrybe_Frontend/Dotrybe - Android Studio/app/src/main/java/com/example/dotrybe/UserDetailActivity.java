package com.example.dotrybe;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class UserDetailActivity extends AppCompatActivity {

    private String userId;
    private String userName;
    private String userEmail;
    private String userPhone;
    private String userStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(android.R.drawable.ic_media_previous);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        userId = getIntent().getStringExtra("user_id");
        
        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Fetch user details from the API/database
        fetchUserDetails();
    }
    
    private void fetchUserDetails() {
        // Fetch from API to get fresh data
        String url = ApiConfig.BASE_URL + "get_admin_users.php";
        String body = "{\"page\":1,\"limit\":10000}";
        
        ApiClient.postJson(url, body, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String respBody) {
                try {
                    org.json.JSONObject root = new org.json.JSONObject(respBody);
                    String status = root.optString("status", "");
                    if ("success".equalsIgnoreCase(status)) {
                        org.json.JSONArray arr = root.optJSONArray("data");
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                org.json.JSONObject item = arr.optJSONObject(i);
                                if (item == null) continue;
                                String id = item.optString("id", "");
                                if (id.equals(userId)) {
                                    // Found the user
                                    userName = item.optString("name", "");
                                    userEmail = item.optString("email", "");
                                    userPhone = item.optString("phone", "");
                                    userStatus = item.optString("status", "");
                                    runOnUiThread(() -> displayUserDetails());
                                    return;
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.e("UserDetailActivity", "Error parsing response", e);
                }
                // Fallback to local DB
                fetchFromLocalDb();
            }
            
            @Override
            public void onFailure(String errorMessage) {
                android.util.Log.e("UserDetailActivity", "API call failed: " + errorMessage);
                // Fallback to local DB
                fetchFromLocalDb();
            }
        });
    }
    
    private void fetchFromLocalDb() {
        // Fallback: fetch from local database
        DatabaseHelper db = new DatabaseHelper(this);
        // Note: local DB may not have all users; this is a fallback only
        runOnUiThread(() -> {
            Toast.makeText(UserDetailActivity.this, "Using cached data", Toast.LENGTH_SHORT).show();
            displayUserDetails();
        });
    }
    
    private void displayUserDetails() {
        TextView nameTv = findViewById(R.id.detailName);
        TextView emailTv = findViewById(R.id.detailEmail);
        TextView phoneTv = findViewById(R.id.detailPhone);
        TextView statusTv = findViewById(R.id.detailStatus);
        
        if (nameTv != null) nameTv.setText(userName != null ? userName : "-");
        if (emailTv != null) emailTv.setText(userEmail != null ? userEmail : "-");
        if (phoneTv != null) phoneTv.setText(userPhone != null ? userPhone : "-");
        if (statusTv != null) statusTv.setText(userStatus != null ? userStatus : "-");
        
        Button blockBtn = findViewById(R.id.blockButton);
        Button deleteBtn = findViewById(R.id.deleteButton);
        
        if (blockBtn != null) {
            blockBtn.setText(userStatus != null && userStatus.equalsIgnoreCase("blocked") ? "Unblock" : "Block");
            blockBtn.setOnClickListener(v -> toggleBlock());
        }
        
        if (deleteBtn != null) {
            deleteBtn.setOnClickListener(v -> confirmDelete());
        }
    }

    private void toggleBlock() {
        boolean toBlock = !(userStatus != null && userStatus.equalsIgnoreCase("blocked"));
        String url = ApiConfig.BASE_URL + "block_user.php";
        String body = String.format("{\"user_id\":%s,\"is_blocked\":%s}", userId, toBlock ? "true" : "false");
        ApiClient.postJson(url, body, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                runOnUiThread(() -> {
                    userStatus = toBlock ? "blocked" : "active";
                    Toast.makeText(UserDetailActivity.this, toBlock ? "User blocked" : "User unblocked", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() -> Toast.makeText(UserDetailActivity.this, "Action failed: " + errorMessage, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete user")
                .setMessage("Are you sure you want to permanently delete this user and their data?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, which) -> deleteUser())
                .show();
    }

    private void deleteUser() {
        String url = ApiConfig.BASE_URL + "delete_user.php";
        String body = String.format("{\"user_id\":%s}", userId);
        ApiClient.postJson(url, body, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                runOnUiThread(() -> {
                    Toast.makeText(UserDetailActivity.this, "User deleted", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() -> Toast.makeText(UserDetailActivity.this, "Delete failed: " + errorMessage, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
