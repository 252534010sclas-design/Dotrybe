package com.example.dotrybe.viewmodel;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.dotrybe.ApiConstants;
import com.example.dotrybe.model.Booking;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminDashboardViewModel extends AndroidViewModel {
    private static final String TAG = "AdminDashboardVM";
    
    private final MutableLiveData<Integer> totalUsersLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalBookingsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> pendingBookingsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> activeServicesLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Booking>> recentBookingsLiveData = new MutableLiveData<>();
    
    private final OkHttpClient client = new OkHttpClient();

    public AdminDashboardViewModel(Application application) {
        super(application);
    }

    public void init(Context context) {
        // Initialize - called from activity
        loadDashboardData();
    }

    public LiveData<Integer> getTotalUsers() {
        return totalUsersLiveData;
    }

    public LiveData<Integer> getTotalBookings() {
        return totalBookingsLiveData;
    }

    public LiveData<Integer> getPendingBookings() {
        return pendingBookingsLiveData;
    }

    public LiveData<Integer> getActiveServices() {
        return activeServicesLiveData;
    }

    public LiveData<List<Booking>> getRecentBookings() {
        return recentBookingsLiveData;
    }

    public void loadDashboardData() {
        // Fetch stats and recent bookings from API
        fetchDashboardStatsFromAPI();
        fetchRecentBookingsFromAPI();
    }

    private void fetchDashboardStatsFromAPI() {
        String url = ApiConstants.GET_ADMIN_DASHBOARD_STATS_URL;
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to fetch dashboard stats", e);
                // keep defaults
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = response.body() != null ? response.body().string() : "";
                try {
                    if (!response.isSuccessful()) {
                        Log.w(TAG, "Dashboard stats response not successful: " + response.code() + " body: " + resp);
                        return;
                    }
                    // Log raw response for debugging (check Logcat tag: AdminDashboardVM)
                    Log.d(TAG, "Dashboard stats raw: " + resp);
                    JSONObject obj = new JSONObject(resp);
                    String statusStr = obj.optString("status", "");
                    boolean ok = "success".equalsIgnoreCase(statusStr) || obj.optBoolean("status", false);
                    JSONObject data = obj.optJSONObject("data");
                    if (data == null) data = obj;

                    if (!ok) {
                        Log.w(TAG, "Dashboard stats API returned non-success status: " + statusStr + " body: " + resp);
                        return;
                    }

                    // API returns numbers as strings in your sample — parse safely using helper
                    int totalUsers = parseIntSafe(data, "total_users", "users");
                    int totalBookings = parseIntSafe(data, "total_bookings", "bookings");
                    int pendingContacts = parseIntSafe(data, "pending_contacts", "pending_bookings", "pending"); // maps to pendingBookingsLiveData
                    int totalServices = parseIntSafe(data, "total_services", "active_services", "services"); // maps to activeServicesLiveData

                    // Log parsed values
                    Log.d(TAG, "Parsed stats - users:" + totalUsers + " bookings:" + totalBookings + " pending:" + pendingContacts + " services:" + totalServices);
                    totalUsersLiveData.postValue(totalUsers);
                    totalBookingsLiveData.postValue(totalBookings);
                    pendingBookingsLiveData.postValue(pendingContacts);
                    activeServicesLiveData.postValue(totalServices);

                    // parse recent_bookings if present
                    if (data.has("recent_bookings")) {
                        JSONArray arr = data.optJSONArray("recent_bookings");
                        if (arr != null) {
                            List<Booking> bookings = new ArrayList<>();
                            for (int i = 0; i < Math.min(arr.length(), 5); i++) {
                                JSONObject item = arr.getJSONObject(i);
                                Booking booking = new Booking(
                                        String.valueOf(item.optInt("id", 0)),
                                        item.optString("service_name", item.optString("name", "Unknown")),
                                        item.optString("user_name", item.optString("user", "User")),
                                        item.optString("booking_date", ""),
                                        item.optString("status", "pending"),
                                        ""
                                );
                                bookings.add(booking);
                            }
                            recentBookingsLiveData.postValue(bookings);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Parse error dashboard stats", e);
                }
            }
        });
    }

    private void fetchRecentBookingsFromAPI() {
        String url = ApiConstants.GET_ALL_BOOKINGS_URL;
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Failed to fetch bookings", e);
                recentBookingsLiveData.postValue(new ArrayList<>());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = response.body() != null ? response.body().string() : "";
                try {
                    JSONObject obj = new JSONObject(resp);
                    boolean status = obj.optBoolean("status", false);
                    if (status) {
                        JSONArray arr = obj.optJSONArray("data");
                        List<Booking> bookings = new ArrayList<>();
                        if (arr != null) {
                            for (int i = 0; i < Math.min(arr.length(), 5); i++) {
                                JSONObject item = arr.getJSONObject(i);
                                Booking booking = new Booking(
                                        String.valueOf(item.optInt("id", 0)),
                                        item.optString("service_name", "Unknown"),
                                        item.optString("user_name", "User"),
                                        item.optString("booking_date", ""),
                                        item.optString("status", "pending"),
                                        ""
                                );
                                bookings.add(booking);
                            }
                        }
                        recentBookingsLiveData.postValue(bookings);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Parse error", e);
                    recentBookingsLiveData.postValue(new ArrayList<>());
                }
            }
        });
    }

    // Helper: safely parse integer values from possible string keys in the JSON
    private int parseIntSafe(org.json.JSONObject data, String... keys) {
        if (data == null || keys == null) return 0;
        for (String k : keys) {
            if (k == null) continue;
            String s = data.optString(k, null);
            if (s != null) {
                s = s.trim();
                if (s.length() == 0 || "null".equalsIgnoreCase(s)) continue;
                try {
                    return Integer.parseInt(s);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return 0;
    }

    public void refreshData() {
        loadDashboardData();
    }
}
