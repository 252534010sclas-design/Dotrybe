package com.example.dotrybe.viewmodel;

import android.app.Application;
import android.content.SharedPreferences;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.dotrybe.model.UserProfile;

public class DashboardViewModel extends AndroidViewModel {
    private final MutableLiveData<UserProfile> userProfileLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> bookingCountLiveData = new MutableLiveData<>();
    private final SharedPreferences sharedPreferences;

    private String keyFor(String base, int userId, String role) {
        if (role == null || role.isEmpty()) role = "user";
        return base + "_" + role + "_" + userId;
    }

    public DashboardViewModel(Application application) {
        super(application);
        this.sharedPreferences = application.getSharedPreferences("user_data", application.MODE_PRIVATE);
        loadDashboardData();
    }

    public LiveData<UserProfile> getUserProfile() {
        return userProfileLiveData;
    }

    public LiveData<Integer> getBookingCount() {
        return bookingCountLiveData;
    }

    public void loadDashboardData() {
        // Load user profile
        android.content.SharedPreferences loginPrefs = getApplication().getSharedPreferences(com.example.dotrybe.ApiConstants.PREF_NAME, getApplication().MODE_PRIVATE);
        int userId = loginPrefs.getInt(com.example.dotrybe.ApiConstants.PREF_USER_ID, 0);

        String name;
        String email;
        String phone;
        String imageUri;

        String role = loginPrefs.getString(com.example.dotrybe.ApiConstants.PREF_USER_ROLE, com.example.dotrybe.ApiConstants.ROLE_USER);

        if (userId > 0) {
            name = sharedPreferences.getString(keyFor("profile_name", userId, role), "User");
            email = sharedPreferences.getString(keyFor("profile_email", userId, role), "user@example.com");
            phone = sharedPreferences.getString(keyFor("profile_phone", userId, role), "");
            imageUri = sharedPreferences.getString(keyFor("profile_image_uri", userId, role), "");
        } else {
            name = sharedPreferences.getString("profile_name", "User");
            email = sharedPreferences.getString("profile_email", "user@example.com");
            phone = sharedPreferences.getString("profile_phone", "");
            imageUri = sharedPreferences.getString("profile_image_uri", "");
        }

        UserProfile profile = new UserProfile(name, email, phone, imageUri);
        userProfileLiveData.setValue(profile);

        // Load booking count
        int bookingCount = sharedPreferences.getInt("booking_count", 0);
        bookingCountLiveData.setValue(bookingCount);
    }

    public void refreshData() {
        loadDashboardData();
    }
}
