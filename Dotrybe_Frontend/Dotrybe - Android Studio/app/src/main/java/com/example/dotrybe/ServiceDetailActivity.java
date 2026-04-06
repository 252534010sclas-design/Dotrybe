package com.example.dotrybe;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ServiceDetailActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_DESCRIPTION = "extra_description";
    public static final String EXTRA_IMAGE_RES = "extra_image_res";
    public static final String EXTRA_SERVICE_ID = "extra_service_id";

    private String serviceName;
    private int serviceId = 0;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_detail);

        sharedPreferences = getSharedPreferences("bookings", MODE_PRIVATE);

        ImageView backButton = findViewById(R.id.backButton);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        Intent intent = getIntent();
        if (intent != null) {
            serviceName = intent.getStringExtra(EXTRA_NAME);
            serviceId = intent.getIntExtra(EXTRA_SERVICE_ID, 0);
        }
        if (serviceName == null) {
            serviceName = "Unknown Service";
        }
        String description = intent != null ? intent.getStringExtra(EXTRA_DESCRIPTION) : null;
        int imageRes = intent != null ? intent.getIntExtra(EXTRA_IMAGE_RES, R.drawable.logo) : R.drawable.logo;

        ImageView imageView = findViewById(R.id.detailImage);
        TextView titleView = findViewById(R.id.detailTitle);
        TextView descView = findViewById(R.id.detailDescription);

        if (imageView != null) {
            imageView.setImageResource(imageRes);
        }
        if (titleView != null) {
            titleView.setText(serviceName);
        }
        if (descView != null) {
            descView.setText(description != null ? description : "");
        }

        Button bookServiceBtn = findViewById(R.id.bookServiceBtn);
        if (bookServiceBtn != null) {
            bookServiceBtn.setOnClickListener(v -> {
                try {
                    bookService();
                } catch (Exception e) {
                    Toast.makeText(this, "Failed to book service: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void bookService() {
        // If user is logged in (server-side), call the server API; otherwise fallback to local prefs
        android.content.SharedPreferences loginPrefs = getSharedPreferences(ApiConstants.PREF_NAME, MODE_PRIVATE);
        int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);

        if (userId > 0 && serviceId > 0) {
            // remote booking
            BookingHelper.bookServiceServer(this, userId, serviceId, serviceName, new BookingHelper.BookingCallback() {
                @Override
                public void onSuccess() {
                    runOnUiThread(() -> {
                        Toast.makeText(ServiceDetailActivity.this, "Service booked successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }

                @Override
                public void onFailure(String error) {
                    runOnUiThread(() -> Toast.makeText(ServiceDetailActivity.this, "Booking failed: " + error, Toast.LENGTH_LONG).show());
                }
            });
            return;
        }

        // fallback: local-only booking (keeps previous behavior)
        if (sharedPreferences == null) {
            Toast.makeText(this, "Booking storage unavailable", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences.Editor editor = sharedPreferences.edit();
        int bookingCount = sharedPreferences.getInt("booking_count", 0);
        bookingCount++;
        editor.putInt("booking_count", bookingCount);
        editor.putString("booking_" + bookingCount + "_name", serviceName);
        editor.putString("booking_" + bookingCount + "_date", java.text.DateFormat.getDateInstance().format(new java.util.Date()));
        editor.apply();

        Toast.makeText(this, "Service booked successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
