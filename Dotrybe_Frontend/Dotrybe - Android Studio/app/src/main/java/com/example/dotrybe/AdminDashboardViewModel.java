package com.example.dotrybe;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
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

public class AdminDashboardViewModel extends ViewModel {
    private static final String TAG = "AdminDashboardVM";

    private final MutableLiveData<Integer> totalUsersLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalBookingsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> pendingBookingsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> activeServicesLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Booking>> recentBookingsLiveData = new MutableLiveData<>();

    private SharedPreferences sharedPreferences;

    // Network
    private final OkHttpClient client = new OkHttpClient();
    // Use ApiConstants.GET_ADMIN_DASHBOARD_STATS_URL for centralized IP management (defined in ApiConstants.java)
    private static final String DASHBOARD_URL = ApiConstants.GET_ADMIN_DASHBOARD_STATS_URL;

    public void init(Context context) {
        this.sharedPreferences = context.getSharedPreferences("bookings", Context.MODE_PRIVATE);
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
        fetchDashboardData();
    }

    public void refreshData() {
        fetchDashboardData();
    }

    private void fetchDashboardData() {
        Log.d(TAG, "=== fetchDashboardData START ===");
        Request request = new Request.Builder()
                .url(DASHBOARD_URL)
                .get()
                .build();

        Log.d(TAG, "Requesting URL: " + DASHBOARD_URL);

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "fetchDashboardData FAILED - Network Error", e);
                applySampleData();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = response.body() != null ? response.body().string() : "";
                Log.d(TAG, "API Response: " + resp);
                Log.d(TAG, "Response Code: " + response.code());
                
                try {
                    JSONObject root = new JSONObject(resp);
                    String status = root.optString("status", "");
                    Log.d(TAG, "Status from API: " + status);
                    
                    if ("success".equalsIgnoreCase(status)) {
                        JSONObject data = root.optJSONObject("data");
                        if (data != null) {
                            int totalUsers = data.optInt("total_users", 0);
                            int totalServices = data.optInt("total_services", 0);
                            int totalBookings = data.optInt("total_bookings", 0);
                            int pendingContacts = data.optInt("pending_contacts", 0);

                            Log.d(TAG, "Stats - Users: " + totalUsers + ", Services: " + totalServices + ", Bookings: " + totalBookings);

                            totalUsersLiveData.postValue(totalUsers);
                            activeServicesLiveData.postValue(totalServices);
                            totalBookingsLiveData.postValue(totalBookings);
                            pendingBookingsLiveData.postValue(pendingContacts);

                            List<Booking> bookings = new ArrayList<>();
                            JSONArray arr = data.optJSONArray("recent_bookings");
                            Log.d(TAG, "Recent bookings array: " + (arr != null ? arr.length() : "NULL"));
                            
                            if (arr != null) {
                                for (int i = 0; i < arr.length(); i++) {
                                    JSONObject item = arr.optJSONObject(i);
                                    if (item == null) {
                                        Log.w(TAG, "Item " + i + " is null");
                                        continue;
                                    }
                                    String id = item.optString("id", "");
                                    String serviceName = item.optString("service_name", "");
                                    String userName = item.optString("user_name", "");
                                    String bookingDate = item.optString("booking_date", "");
                                    String price = item.optString("price", "$0");
                                    
                                    Log.d(TAG, "Parsing booking " + i + ": id=" + id + ", user=" + userName + ", service=" + serviceName + ", date=" + bookingDate + ", price=" + price);
                                    bookings.add(new Booking(id, serviceName, userName, bookingDate, "", price));
                                }
                            }

                            Log.d(TAG, "Total bookings parsed: " + bookings.size());
                            recentBookingsLiveData.postValue(bookings);
                            Log.d(TAG, "Posted bookings to LiveData");
                            return;
                        } else {
                            Log.w(TAG, "data object is NULL");
                        }
                    } else {
                        Log.w(TAG, "Status is not success: " + status);
                    }
                    applySampleData();
                } catch (Exception ex) {
                    Log.e(TAG, "Error parsing dashboard response", ex);
                    ex.printStackTrace();
                    applySampleData();
                }
            }
        });
    }

    private void applySampleData() {
        // Show empty data if API fails - only real database data will be displayed
        totalUsersLiveData.postValue(0);
        totalBookingsLiveData.postValue(0);
        pendingBookingsLiveData.postValue(0);
        activeServicesLiveData.postValue(0);
        recentBookingsLiveData.postValue(new ArrayList<>());
    }
}
