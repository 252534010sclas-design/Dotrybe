package com.example.dotrybe;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.Booking;

import java.util.ArrayList;
import java.util.List;

public class UserBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecentBookingsAdapter adapter;
    private List<Booking> bookings = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_bookings); // reuse layout

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setTitle("My Bookings");
            toolbar.setNavigationIcon(android.R.drawable.ic_media_previous);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // update subtitle
        android.widget.TextView subtitle = findViewById(R.id.subtitle);
        if (subtitle != null) subtitle.setText("View your bookings only");

        recyclerView = findViewById(R.id.bookingsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecentBookingsAdapter();
        recyclerView.setAdapter(adapter);

        fetchUserBookings();
    }

    private void fetchUserBookings() {
        SharedPreferences prefs = getSharedPreferences(ApiConstants.PREF_NAME, MODE_PRIVATE);
        int userId = prefs.getInt(ApiConstants.PREF_USER_ID, 0);
        if (userId <= 0) {
            adapter.setBookings(new ArrayList<>());
            return;
        }

        String url = ApiConstants.GET_USER_BOOKINGS_URL + "?user_id=" + userId;
        okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(okhttp3.Call call, java.io.IOException e) {
                android.util.Log.e("UserBookingsActivity", "Failed to fetch bookings", e);
                runOnUiThread(() -> adapter.setBookings(new ArrayList<>()));
            }

            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) throws java.io.IOException {
                String resp = response.body() != null ? response.body().string() : "";
                try {
                    org.json.JSONObject root = new org.json.JSONObject(resp);
                    boolean status = root.optBoolean("status", false);
                    if (status) {
                        org.json.JSONArray arr = root.optJSONArray("bookings");
                        List<Booking> list = new ArrayList<>();
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                org.json.JSONObject item = arr.optJSONObject(i);
                                if (item == null) continue;
                                String id = item.optString("id", "");
                                String serviceName = item.optString("name", "");
                                String bookingDate = item.optString("booking_date", "");
                                String statusStr = item.optString("status", "");
                                list.add(new Booking(id, serviceName, "", bookingDate, statusStr, ""));
                            }
                        }
                        final List<Booking> finalList = list;
                        runOnUiThread(() -> adapter.setBookings(finalList));
                        return;
                    }
                } catch (Exception e) {
                    android.util.Log.e("UserBookingsActivity", "Parse error", e);
                }
                runOnUiThread(() -> adapter.setBookings(new ArrayList<>()));
            }
        });
    }
}
