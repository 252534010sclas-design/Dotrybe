package com.example.dotrybe;

import android.os.Bundle;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.example.dotrybe.viewmodel.AdminDashboardViewModel;

public class AdminLandingActivity extends BaseAdminActivity {
    private AdminDashboardViewModel viewModel;
    private BookingAdapter bookingAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
            // inflate the admin landing content into base layout
            setContentLayout(R.layout.content_admin_landing);

            // Initialize ViewModel
            viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);
            // Ensure ViewModel loads data (some implementations require init(context))
            try { viewModel.init(this); } catch (Exception ignored) {}

            // Setup RecyclerView for bookings
            androidx.recyclerview.widget.RecyclerView bookingsRecyclerView = findViewById(R.id.bookingsRecyclerView);
            if (bookingsRecyclerView != null) {
                bookingAdapter = new BookingAdapter();
                bookingsRecyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
                bookingsRecyclerView.setAdapter(bookingAdapter);
            }

            // Setup Views
            TextView totalUsersCount = findViewById(R.id.totalUsersCount);
            TextView totalBookingsCount = findViewById(R.id.totalBookingsCount);

            // Observe LiveData
            if (totalUsersCount != null) {
                viewModel.getTotalUsers().observe(this, count -> totalUsersCount.setText(String.valueOf(count)));
            }
            if (totalBookingsCount != null) {
                viewModel.getTotalBookings().observe(this, count -> totalBookingsCount.setText(String.valueOf(count)));
            }
            if (bookingAdapter != null) {
                viewModel.getRecentBookings().observe(this, bookings -> bookingAdapter.setBookings(bookings));
            }
        } catch (Exception e) {
            android.util.Log.e("AdminLandingActivity", "Error in onCreate", e);
            android.widget.Toast.makeText(this, "Error loading admin dashboard: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.refreshData();
    }
}
