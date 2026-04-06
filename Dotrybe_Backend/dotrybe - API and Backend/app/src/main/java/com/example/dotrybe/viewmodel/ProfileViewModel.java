package com.example.dotrybe.viewmodel;

import android.app.Application;
import android.content.SharedPreferences;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.dotrybe.model.UserProfile;
import com.example.dotrybe.ApiConstants;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;

public class ProfileViewModel extends AndroidViewModel {
    private final MutableLiveData<UserProfile> profileLiveData = new MutableLiveData<>();
    private final SharedPreferences sharedPreferences;
    private final OkHttpClient client = new OkHttpClient();
    private final Application app;

    public ProfileViewModel(Application application) {
        super(application);
        this.sharedPreferences = application.getSharedPreferences("user_data", application.MODE_PRIVATE);
        this.app = application;
        loadProfile();
    }

    private String keyFor(String base, int userId, String role) {
        if (role == null || role.isEmpty()) role = "user";
        return base + "_" + role + "_" + userId;
    }

    public LiveData<UserProfile> getProfile() {
        return profileLiveData;
    }

    public void loadProfile() {
        // Try to fetch from server based on logged-in id and role; fall back to cached values
        SharedPreferences loginPrefs = app.getSharedPreferences(ApiConstants.PREF_NAME, app.MODE_PRIVATE);
        int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);
        String role = loginPrefs.getString(ApiConstants.PREF_USER_ROLE, ApiConstants.ROLE_USER);

        if (userId > 0) {
            if (ApiConstants.ROLE_ADMIN.equalsIgnoreCase(role)) {
                fetchAdminProfile(userId);
                return;
            } else {
                fetchUserProfile(userId);
                return;
            }
        }

        // fallback to local cache (no logged-in id)
        String name = sharedPreferences.getString("profile_name", "John Doe");
        String email = sharedPreferences.getString("profile_email", "john@example.com");
        String phone = sharedPreferences.getString("profile_phone", "+1234567890");
        String imageUri = sharedPreferences.getString("profile_image_uri", "");
        UserProfile profile = new UserProfile(name, email, phone, imageUri);
        profileLiveData.setValue(profile);
    }

    private void fetchAdminProfile(int adminId) {
        try {
            JSONObject body = new JSONObject();
            body.put("admin_id", adminId);
            Request req = new Request.Builder()
                    .url(ApiConstants.GET_ADMIN_PROFILE_URL)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json; charset=utf-8")))
                    .build();

            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("ProfileVM", "fetch admin fail", e);
                    // fallback to cache
                    loadProfileFromCache();
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    try {
                        JSONObject obj = new JSONObject(resp);
                        boolean ok = "success".equalsIgnoreCase(obj.optString("status", ""));
                        if (ok) {
                            JSONObject data = obj.optJSONObject("data");
                            if (data != null) {
                                String name = data.optString("name", data.optString("username", "Admin"));
                                String email = data.optString("email", "");
                                String phone = data.optString("phone", "");
                                String image = data.optString("profile_picture", "");
                                // cache per-admin
                                sharedPreferences.edit()
                                    .putString(keyFor("profile_name", adminId, ApiConstants.ROLE_ADMIN), name)
                                    .putString(keyFor("profile_email", adminId, ApiConstants.ROLE_ADMIN), email)
                                    .putString(keyFor("profile_phone", adminId, ApiConstants.ROLE_ADMIN), phone)
                                    .putString(keyFor("profile_image_uri", adminId, ApiConstants.ROLE_ADMIN), image)
                                    .apply();
                                UserProfile p = new UserProfile(name, email, phone, image);
                                profileLiveData.postValue(p);
                                return;
                            }
                        }
                    } catch (Exception e) {
                        android.util.Log.e("ProfileVM", "parse admin", e);
                    }
                    loadProfileFromCache();
                }
            });
        } catch (Exception e) {
            android.util.Log.e("ProfileVM", "build admin body", e);
            loadProfileFromCache();
        }
    }

    private void fetchUserProfile(int userId) {
        try {
            JSONObject body = new JSONObject();
            body.put("user_id", userId);
            Request req = new Request.Builder()
                    .url(ApiConstants.GET_USER_PROFILE_URL)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json; charset=utf-8")))
                    .build();

            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("ProfileVM", "fetch user fail", e);
                    loadProfileFromCache();
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    try {
                        JSONObject obj = new JSONObject(resp);
                        boolean ok = "success".equalsIgnoreCase(obj.optString("status", ""));
                        if (ok) {
                            JSONObject data = obj.optJSONObject("data");
                            if (data != null) {
                                String name = data.optString("name", "User");
                                String email = data.optString("email", "");
                                String phone = data.optString("phone", "");
                                String image = data.optString("profile_picture", "");
                                // cache per-user
                                sharedPreferences.edit()
                                    .putString(keyFor("profile_name", userId, ApiConstants.ROLE_USER), name)
                                    .putString(keyFor("profile_email", userId, ApiConstants.ROLE_USER), email)
                                    .putString(keyFor("profile_phone", userId, ApiConstants.ROLE_USER), phone)
                                    .putString(keyFor("profile_image_uri", userId, ApiConstants.ROLE_USER), image)
                                    .apply();
                                UserProfile p = new UserProfile(name, email, phone, image);
                                profileLiveData.postValue(p);
                                return;
                            }
                        }
                    } catch (Exception e) {
                        android.util.Log.e("ProfileVM", "parse user", e);
                    }
                    loadProfileFromCache();
                }
            });
        } catch (Exception e) {
            android.util.Log.e("ProfileVM", "build user body", e);
            loadProfileFromCache();
        }
    }

    private void loadProfileFromCache() {
        SharedPreferences loginPrefs = app.getSharedPreferences(ApiConstants.PREF_NAME, app.MODE_PRIVATE);
        int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);
        if (userId > 0) {
            String keyRole = loginPrefs.getString(ApiConstants.PREF_USER_ROLE, ApiConstants.ROLE_USER);
            String name = sharedPreferences.getString(keyFor("profile_name", userId, keyRole), "John Doe");
            String email = sharedPreferences.getString(keyFor("profile_email", userId, keyRole), "john@example.com");
            String phone = sharedPreferences.getString(keyFor("profile_phone", userId, keyRole), "+1234567890");
            String imageUri = sharedPreferences.getString(keyFor("profile_image_uri", userId, keyRole), "");
            UserProfile profile = new UserProfile(name, email, phone, imageUri);
            profileLiveData.postValue(profile);
        } else {
            String name = sharedPreferences.getString("profile_name", "John Doe");
            String email = sharedPreferences.getString("profile_email", "john@example.com");
            String phone = sharedPreferences.getString("profile_phone", "+1234567890");
            String imageUri = sharedPreferences.getString("profile_image_uri", "");
            UserProfile profile = new UserProfile(name, email, phone, imageUri);
            profileLiveData.postValue(profile);
        }
    }

    public void updateProfile(String name, String email, String phone) {
        // determine if admin or user and call appropriate update API
        SharedPreferences loginPrefs = app.getSharedPreferences(ApiConstants.PREF_NAME, app.MODE_PRIVATE);
        int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);
        String role = loginPrefs.getString(ApiConstants.PREF_USER_ROLE, ApiConstants.ROLE_USER);

        if (userId <= 0) {
            // fallback to local update
            sharedPreferences.edit()
                    .putString("profile_name", name)
                    .putString("profile_email", email)
                    .putString("profile_phone", phone)
                    .apply();
            loadProfileFromCache();
            return;
        }

        try {
            JSONObject body = new JSONObject();
            if (ApiConstants.ROLE_ADMIN.equalsIgnoreCase(role)) {
                body.put("admin_id", userId);
            } else {
                body.put("user_id", userId);
            }
            body.put("name", name);
            body.put("email", email);
            body.put("phone", phone);

            String url = ApiConstants.ROLE_ADMIN.equalsIgnoreCase(role) ? ApiConstants.UPDATE_ADMIN_PROFILE_URL : ApiConstants.UPDATE_USER_PROFILE_URL;

            Request req = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json; charset=utf-8")))
                    .build();

            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("ProfileVM","update fail", e);
                    // still update local cache
                    String keyRole = loginPrefs.getString(ApiConstants.PREF_USER_ROLE, ApiConstants.ROLE_USER);
                    sharedPreferences.edit()
                        .putString(keyFor("profile_name", userId, keyRole), name)
                        .putString(keyFor("profile_email", userId, keyRole), email)
                        .putString(keyFor("profile_phone", userId, keyRole), phone)
                        .apply();
                    loadProfileFromCache();
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    android.util.Log.d("ProfileVM", "update resp: " + resp);
                    // on success update cache and reload
                        String keyRole = loginPrefs.getString(ApiConstants.PREF_USER_ROLE, ApiConstants.ROLE_USER);
                        sharedPreferences.edit()
                            .putString(keyFor("profile_name", userId, keyRole), name)
                            .putString(keyFor("profile_email", userId, keyRole), email)
                            .putString(keyFor("profile_phone", userId, keyRole), phone)
                            .apply();
                    loadProfileFromCache();
                }
            });
        } catch (Exception e) {
            android.util.Log.e("ProfileVM","build update body", e);
                String keyRole = loginPrefs.getString(ApiConstants.PREF_USER_ROLE, ApiConstants.ROLE_USER);
                sharedPreferences.edit()
                    .putString(keyFor("profile_name", userId, keyRole), name)
                    .putString(keyFor("profile_email", userId, keyRole), email)
                    .putString(keyFor("profile_phone", userId, keyRole), phone)
                    .apply();
            loadProfileFromCache();
        }
    }

    public void updateProfileImage(String imageUri) {
        SharedPreferences loginPrefs = app.getSharedPreferences(ApiConstants.PREF_NAME, app.MODE_PRIVATE);
        int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);
        String keyRole = loginPrefs.getString(ApiConstants.PREF_USER_ROLE, ApiConstants.ROLE_USER);
        if (userId > 0) {
            sharedPreferences.edit()
                .putString(keyFor("profile_image_uri", userId, keyRole), imageUri)
                .apply();
        } else {
            sharedPreferences.edit()
                .putString("profile_image_uri", imageUri)
                .apply();
        }

        loadProfile();
    }
}
