package com.example.dotrybe;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.Booking;

import java.util.ArrayList;
import java.util.List;

public class AdminBookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecentBookingsAdapter adapter;
    private List<Booking> allBookings = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_bookings);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(android.R.drawable.ic_media_previous);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        recyclerView = findViewById(R.id.bookingsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RecentBookingsAdapter();
        recyclerView.setAdapter(adapter);

        // Fetch bookings from API
        fetchBookingsFromApi();

        EditText search = findViewById(R.id.searchEditText);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applySearch(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchBookingsFromApi() {
        String url = ApiConstants.GET_ALL_BOOKINGS_URL;
        android.util.Log.d("AdminBookingsActivity", "Fetching bookings from: " + url);
        
        okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(okhttp3.Call call, java.io.IOException e) {
                android.util.Log.e("AdminBookingsActivity", "API call failed", e);
                runOnUiThread(() -> loadSampleData());
            }

            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) throws java.io.IOException {
                String respBody = response.body() != null ? response.body().string() : "";
                android.util.Log.d("AdminBookingsActivity", "Response: " + respBody);
                
                try {
                    org.json.JSONObject root = new org.json.JSONObject(respBody);
                    String status = root.optString("status", "");
                    android.util.Log.d("AdminBookingsActivity", "Status: " + status);
                    
                    if ("success".equalsIgnoreCase(status)) {
                        org.json.JSONArray arr = root.optJSONArray("data");
                        List<Booking> list = new ArrayList<>();
                        
                        if (arr != null) {
                            android.util.Log.d("AdminBookingsActivity", "Bookings count: " + arr.length());
                            for (int i = 0; i < arr.length(); i++) {
                                org.json.JSONObject item = arr.optJSONObject(i);
                                if (item == null) continue;
                                
                                String bookingId = item.optString("id", "");
                                String serviceName = item.optString("service_name", "");
                                String userName = item.optString("user_name", "");
                                String bookingDate = item.optString("booking_date", "");
                                String price = item.optString("price", "$0");
                                
                                android.util.Log.d("AdminBookingsActivity", 
                                    "Booking: " + userName + " | " + serviceName + " | " + bookingDate);
                                
                                list.add(new Booking(bookingId, serviceName, userName, bookingDate, "", price));
                            }
                        }
                        
                        final List<Booking> finalList = list;
                        runOnUiThread(() -> {
                            allBookings = finalList;
                            adapter.setBookings(allBookings);
                            android.util.Log.d("AdminBookingsActivity", "UI updated with " + allBookings.size() + " bookings");
                        });
                        return;
                    }
                } catch (Exception e) {
                    android.util.Log.e("AdminBookingsActivity", "Error parsing response", e);
                }
                
                runOnUiThread(() -> loadSampleData());
            }
        });
    }

    private void loadSampleData() {
        // Empty - no sample data fallback, only real database data
        adapter.setBookings(new ArrayList<>());
    }

    private void applySearch(String q) {
        if (q == null || q.trim().isEmpty()) { adapter.setBookings(allBookings); return; }
        String lower = q.toLowerCase();
        List<Booking> filtered = new ArrayList<>();
        for (Booking b : allBookings) {
            if ((b.getUserName() != null && b.getUserName().toLowerCase().contains(lower)) ||
                (b.getServiceName() != null && b.getServiceName().toLowerCase().contains(lower))) {
                filtered.add(b);
            }
        }
        adapter.setBookings(filtered);
    }
}
