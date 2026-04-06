package com.example.dotrybe;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class AdminDashboardActivity extends BaseAdminActivity {
    private AdminDashboardViewModel viewModel;
    private RecentBookingsAdapter bookingsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
            setContentLayout(R.layout.content_admin_dashboard);

            // Initialize ViewModel
            viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);
            viewModel.init(this);

            // Initialize UI elements
            setupStatisticsViews();
            setupRecentBookingsRecyclerView();

            // Back button - optional since we have drawer
            ImageView backButton = findViewById(R.id.backButton);
            if (backButton != null) {
                backButton.setOnClickListener(v -> finish());
            }

        } catch (Exception e) {
            android.util.Log.e("AdminDashboardActivity", "Error in onCreate", e);
            android.widget.Toast.makeText(this, "Error loading dashboard: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupStatisticsViews() {
        // Total Users
        TextView totalUsersCount = findViewById(R.id.totalUsersCount);
        if (totalUsersCount != null) {
            viewModel.getTotalUsers().observe(this, count -> 
                totalUsersCount.setText(String.format("%,d", count))
            );
        }

        // Total Bookings
        TextView totalBookingsCount = findViewById(R.id.totalBookingsCount);
        if (totalBookingsCount != null) {
            viewModel.getTotalBookings().observe(this, count -> 
                totalBookingsCount.setText(String.format("%,d", count))
            );
        }

        // Pending Bookings
        TextView pendingBookingsCount = findViewById(R.id.pendingBookingsCount);
        if (pendingBookingsCount != null) {
            viewModel.getPendingBookings().observe(this, count -> 
                pendingBookingsCount.setText(String.valueOf(count))
            );
        }

        // Active Services
        TextView activeServicesCount = findViewById(R.id.activeServicesCount);
        if (activeServicesCount != null) {
            viewModel.getActiveServices().observe(this, count -> 
                activeServicesCount.setText(String.valueOf(count))
            );
        }
    }

    private void setupRecentBookingsRecyclerView() {
        RecyclerView bookingsRecyclerView = findViewById(R.id.recentBookingsRecyclerView);
        if (bookingsRecyclerView != null) {
            bookingsAdapter = new RecentBookingsAdapter();
            bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            bookingsRecyclerView.setAdapter(bookingsAdapter);

            // Observe recent bookings
            viewModel.getRecentBookings().observe(this, bookings -> {
                if (bookingsAdapter != null && bookings != null) {
                    bookingsAdapter.setBookings(bookings);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.refreshData();
        }
    }
}
