package com.example.dotrybe;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.example.dotrybe.model.Booking;
import com.example.dotrybe.model.NotificationItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import androidx.lifecycle.ViewModelProvider;
import com.example.dotrybe.viewmodel.ProfileViewModel;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONObject;

public class UserDashboardActivity extends AppCompatActivity {

    private RecyclerView userBookingsRecyclerView;
    private RecentBookingsAdapter bookingsAdapter;
    private BroadcastReceiver bookingReceiver;
    private ProfileViewModel profileViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        userBookingsRecyclerView = findViewById(R.id.userRecentBookingsRecyclerView);
        if (userBookingsRecyclerView != null) {
            userBookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            bookingsAdapter = new RecentBookingsAdapter();
            userBookingsRecyclerView.setAdapter(bookingsAdapter);
        }

        // receiver will recreate activity when booking occurs so UI reflects new data
        bookingReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // Refresh bookings when a new booking is created
                try {
                    fetchUserBookings();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

        // Fetch user bookings on first load
        fetchUserBookings();

        // Profile ViewModel: update displayed user name
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        TextView userNameText = findViewById(R.id.userNameText);
        // set initial name from login prefs
        SharedPreferences loginPrefs = getSharedPreferences(ApiConstants.PREF_NAME, MODE_PRIVATE);
        String initialName = loginPrefs.getString(ApiConstants.PREF_USER_NAME, null);
        if (initialName != null && userNameText != null) userNameText.setText(initialName);

        profileViewModel.getProfile().observe(this, profile -> {
            if (profile != null && userNameText != null) {
                String name = profile.getName();
                if (name != null && !name.isEmpty()) userNameText.setText(name);
            }
        });

        View bookServicesCard = findViewById(R.id.bookServicesCard);
        if (bookServicesCard != null) {
            bookServicesCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(UserDashboardActivity.this, UserServicesActivity.class);
                    startActivity(intent);
                }
            });
        }

        View aiToolsCard = findViewById(R.id.aiToolsCard);
        if (aiToolsCard != null) {
            aiToolsCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(UserDashboardActivity.this, AiToolsActivity.class);
                    startActivity(intent);
                }
            });
        }

        View contactAdminCard = findViewById(R.id.contactAdminCard);
        if (contactAdminCard != null) {
            contactAdminCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(UserDashboardActivity.this, ContactSupportActivity.class);
                    startActivity(intent);
                }
            });
        }

        View viewProfileButton = findViewById(R.id.viewProfileButton);
        if (viewProfileButton != null) {
            viewProfileButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(UserDashboardActivity.this, MyProfileActivity.class);
                    startActivity(intent);
                }
            });
        }

        View userProfileIcon = findViewById(R.id.userProfileIcon);
        if (userProfileIcon != null) {
            userProfileIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(UserDashboardActivity.this, MyProfileActivity.class);
                    startActivity(intent);
                }
            });
        }

        View notifIcon = findViewById(R.id.notificationIcon);
        if(notifIcon != null){
            notifIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(UserDashboardActivity.this, NotificationsActivity.class);
                    startActivity(i);
                }
            });
        }

        // "View All" link for recent bookings
        TextView viewAll = findViewById(R.id.viewAllText);
        if (viewAll != null) {
            viewAll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Open the bookings list for the current user only
                    Intent intent = new Intent(UserDashboardActivity.this, UserBookingsActivity.class);
                    startActivity(intent);
                }
            });
        }
    }

    private void fetchUserBookings() {
        SharedPreferences loginPrefs = getSharedPreferences(ApiConstants.PREF_NAME, MODE_PRIVATE);
        int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);
        String userName = loginPrefs.getString(ApiConstants.PREF_USER_NAME, "User");

        if (userId <= 0) {
            if (bookingsAdapter != null) {
                bookingsAdapter.setBookings(new ArrayList<>());
            }
            return;
        }

        String url = ApiConstants.GET_USER_BOOKINGS_URL + "?user_id=" + userId;
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                android.util.Log.e("UserDashboardActivity", "Failed to fetch bookings", e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = response.body() != null ? response.body().string() : "";
                try {
                    JSONObject obj = new JSONObject(resp);
                    boolean status = obj.optBoolean("status", false);
                    if (status) {
                        JSONArray arr = obj.optJSONArray("bookings");
                        List<Booking> bookings = new ArrayList<>();
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject item = arr.getJSONObject(i);
                                // API returns: id, name (service name), booking_date, status
                                Booking booking = new Booking(
                                        String.valueOf(item.optInt("id", 0)),
                                        item.optString("name", "Unknown Service"),  // name = service name
                                        userName,  // user name from login prefs
                                        item.optString("booking_date", ""),
                                        item.optString("status", "pending"),
                                        ""
                                );
                                bookings.add(booking);
                            }
                        }
                        runOnUiThread(() -> {
                            if (bookingsAdapter != null) {
                                bookingsAdapter.setBookings(bookings);
                            }
                        });
                    }
                } catch (Exception e) {
                    android.util.Log.e("UserDashboardActivity", "Parse error", e);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge();
        // register receiver
        try {
            registerReceiver(bookingReceiver, new IntentFilter(ApiConstants.ACTION_BOOKING_CREATED));
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    protected void onPause() {
        super.onPause();
        try { unregisterReceiver(bookingReceiver); } catch (Exception ignored) {}
    }

    private void updateNotificationBadge(){
        SharedPreferences prefs = getSharedPreferences("admin_prefs", MODE_PRIVATE);
        String json = prefs.getString("notifications_json", null);
        int count = 0;
        if(json != null){
            Type t = new TypeToken<List<NotificationItem>>(){}.getType();
            List<NotificationItem> list = new Gson().fromJson(json, t);
            if(list != null) count = list.size();
        }

        TextView badge = findViewById(R.id.notificationBadge);
        if(badge != null){
            if(count <= 0){
                badge.setVisibility(View.GONE);
            } else {
                badge.setVisibility(View.VISIBLE);
                String text = count > 99 ? "99+" : String.valueOf(count);
                badge.setText(text);
            }
        }
    }
}
