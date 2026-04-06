package com.example.dotrybe;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.AdminUser;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin Users Management Screen
 * Displays all users from the remote database (XAMPP)
 * No local database cache - only remote API data
 */
public class AdminUsersActivity extends AppCompatActivity implements AdminUsersAdapter.Callback {

    private RecyclerView recyclerView;
    private AdminUsersAdapter adapter;
    private List<AdminUser> users = new ArrayList<>();
    private List<AdminUser> allUsers = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);

        // Setup toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(android.R.drawable.ic_media_previous);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // Setup recycler view
        recyclerView = findViewById(R.id.usersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch users from API
        loadUsersFromApi();

        // Setup search
        EditText searchField = findViewById(R.id.searchEditText);
        if (searchField != null) {
            searchField.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterUsers(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this screen
        loadUsersFromApi();
    }

    /**
     * Fetch users from remote API (XAMPP database)
     * Only source of truth is the remote database
     */
    private void loadUsersFromApi() {
        String url = ApiConfig.BASE_URL + "get_admin_users.php";
        String body = "{\"page\":1,\"limit\":10000}";

        ApiClient.postJson(url, body, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    org.json.JSONObject root = new org.json.JSONObject(response);
                    String status = root.optString("status", "");

                    if ("success".equalsIgnoreCase(status)) {
                        org.json.JSONArray dataArray = root.optJSONArray("data");
                        List<AdminUser> loadedUsers = new ArrayList<>();

                        if (dataArray != null) {
                            for (int i = 0; i < dataArray.length(); i++) {
                                org.json.JSONObject userObj = dataArray.optJSONObject(i);
                                if (userObj == null) continue;

                                String userId = userObj.optString("id", "");
                                String name = userObj.optString("name", "");
                                String email = userObj.optString("email", "");
                                String phone = userObj.optString("phone", "");
                                String statusStr = userObj.optString("status", "");
                                int totalBookings = userObj.optInt("total_bookings", 0);

                                AdminUser user = new AdminUser(userId, name, email, phone, statusStr, totalBookings);
                                loadedUsers.add(user);
                            }
                        }

                        runOnUiThread(() -> {
                            allUsers = loadedUsers;
                            users = new ArrayList<>(loadedUsers);
                            adapter = new AdminUsersAdapter(users, AdminUsersActivity.this);
                            recyclerView.setAdapter(adapter);
                            updateCounts();
                        });
                        return;
                    }

                    runOnUiThread(() -> {
                        Toast.makeText(AdminUsersActivity.this, "API Error: " + status, Toast.LENGTH_SHORT).show();
                    });

                } catch (Exception e) {
                    // Log and show the raw server response to help debug HTML/warning output
                    android.util.Log.e("AdminUsersActivity", "Error parsing API response", e);
                    android.util.Log.e("AdminUsersActivity", "Raw response: " + response);
                    final String raw = response != null ? response : "";
                    final String display = raw.length() > 2000 ? raw.substring(0, 2000) + "... (truncated)" : raw;
                    runOnUiThread(() -> {
                        Toast.makeText(AdminUsersActivity.this, "Server returned non-JSON response. See details.", Toast.LENGTH_LONG).show();
                        try {
                            new androidx.appcompat.app.AlertDialog.Builder(AdminUsersActivity.this)
                                    .setTitle("Server response (debug)")
                                    .setMessage(display)
                                    .setPositiveButton("OK", null)
                                    .show();
                        } catch (Exception ex) {
                            // fallback: if UI can't show dialog, at least log
                            android.util.Log.e("AdminUsersActivity", "Failed to show dialog", ex);
                        }
                    });
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                android.util.Log.e("AdminUsersActivity", "API call failed: " + errorMessage);
                runOnUiThread(() -> {
                    Toast.makeText(AdminUsersActivity.this, "Network error: " + errorMessage, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    /**
     * Filter users by search query
     */
    private void filterUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            users = new ArrayList<>(allUsers);
        } else {
            String lowerQuery = query.toLowerCase();
            users = new ArrayList<>();
            for (AdminUser user : allUsers) {
                boolean matches = false;
                if (user.getName() != null && user.getName().toLowerCase().contains(lowerQuery)) {
                    matches = true;
                }
                if (user.getEmail() != null && user.getEmail().toLowerCase().contains(lowerQuery)) {
                    matches = true;
                }
                if (matches) {
                    users.add(user);
                }
            }
        }
        adapter = new AdminUsersAdapter(users, AdminUsersActivity.this);
        recyclerView.setAdapter(adapter);
    }

    /**
     * Update the counts at the top (total, active, blocked)
     */
    private void updateCounts() {
        int totalCount = allUsers.size();
        int activeCount = 0;
        int blockedCount = 0;

        for (AdminUser user : allUsers) {
            if ("blocked".equalsIgnoreCase(user.getStatus())) {
                blockedCount++;
            } else {
                activeCount++;
            }
        }

        TextView totalTv = findViewById(R.id.totalUsersCount);
        TextView activeTv = findViewById(R.id.activeUsersCount);
        TextView blockedTv = findViewById(R.id.blockedUsersCount);

        if (totalTv != null) totalTv.setText(String.valueOf(totalCount));
        if (activeTv != null) activeTv.setText(String.valueOf(activeCount));
        if (blockedTv != null) blockedTv.setText(String.valueOf(blockedCount));
    }

    /**
     * Handle user view click - open detail screen
     */
    @Override
    public void onView(AdminUser user) {
        if (user == null) {
            Toast.makeText(this, "User data is null", Toast.LENGTH_SHORT).show();
            return;
        }

        android.content.Intent intent = new android.content.Intent(this, UserDetailActivity.class);
        intent.putExtra("user_id", user.getId());
        startActivity(intent);
    }
}
