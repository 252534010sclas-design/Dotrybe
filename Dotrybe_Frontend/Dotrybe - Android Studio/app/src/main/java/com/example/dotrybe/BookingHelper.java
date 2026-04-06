package com.example.dotrybe;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.text.DateFormat;
import java.util.Date;
import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Helper for booking actions. Provides a local SharedPreferences fallback and
 * a remote booking method that calls the server API.
 */
public class BookingHelper {

    private static final String PREFS_NAME = "bookings";
    private static final String KEY_COUNT = "booking_count";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public interface BookingCallback {
        void onSuccess();
        void onFailure(String error);
    }

    /**
     * Local-only booking (keeps existing behavior) — synchronous commit.
     */
    public static boolean bookService(Context context, String serviceName) {
        if (context == null || serviceName == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        int bookingCount = prefs.getInt(KEY_COUNT, 0);
        bookingCount++;
        editor.putInt(KEY_COUNT, bookingCount);
        editor.putString("booking_" + bookingCount + "_name", serviceName);
        editor.putString("booking_" + bookingCount + "_date", DateFormat.getDateInstance().format(new Date()));
        return editor.commit();
    }

    /**
     * Remote booking: calls server API to create booking. On success it updates
     * the user's local booking_count in the `user_data` preferences so the
     * dashboard/menus that read that value will reflect the new booking.
     *
     * @param context application/activity context
     * @param userId id of logged-in user
     * @param serviceId id of service to book
     * @param serviceName human-friendly name (used to store recent entry locally)
     */
    public static void bookServiceServer(Context context, int userId, int serviceId, String serviceName, BookingCallback callback) {
        if (context == null || userId <= 0 || serviceId <= 0) {
            if (callback != null) callback.onFailure("Invalid parameters");
            return;
        }

        OkHttpClient client = new OkHttpClient();
        try {
            org.json.JSONObject bodyJson = new org.json.JSONObject();
            bodyJson.put("user_id", userId);
            bodyJson.put("service_id", serviceId);

            RequestBody body = RequestBody.create(bodyJson.toString(), JSON);
            Request request = new Request.Builder()
                    .url(ApiConstants.BOOK_SERVICE_URL)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e("BookingHelper", "bookServiceServer network error", e);
                    if (callback != null) callback.onFailure(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    try {
                        org.json.JSONObject obj = new org.json.JSONObject(resp);
                        boolean status = obj.optBoolean("status", false);
                        if (status) {
                            // Update user's local booking_count so UIs that read it will refresh
                            SharedPreferences userPrefs = context.getSharedPreferences("user_data", Context.MODE_PRIVATE);
                            int bookingCount = userPrefs.getInt("booking_count", 0) + 1;
                            SharedPreferences.Editor editor = userPrefs.edit();
                            editor.putInt("booking_count", bookingCount);
                            // store a simple recent entry
                            editor.putString("recent_booking_" + bookingCount + "_name", serviceName == null ? "" : serviceName);
                            editor.putString("recent_booking_" + bookingCount + "_date", DateFormat.getDateInstance().format(new Date()));
                            editor.apply();

                            // Notify other parts of the app that a booking was created
                            try {
                                android.content.Intent intent = new android.content.Intent(ApiConstants.ACTION_BOOKING_CREATED);
                                context.sendBroadcast(intent);
                            } catch (Exception e) {
                                Log.w("BookingHelper", "failed to send booking broadcast", e);
                            }

                            if (callback != null) callback.onSuccess();
                        } else {
                            String message = obj.optString("message", "Booking failed");
                            if (callback != null) callback.onFailure(message);
                        }
                    } catch (Exception e) {
                        Log.e("BookingHelper", "bookServiceServer parse error", e);
                        if (callback != null) callback.onFailure(e.getMessage());
                    }
                }
            });
        } catch (Exception e) {
            if (callback != null) callback.onFailure(e.getMessage());
        }
    }
}
