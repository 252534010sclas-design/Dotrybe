package com.example.dotrybe;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.DrawerMenuItem;

import java.util.ArrayList;
import java.util.List;

public class BaseAdminActivity extends AppCompatActivity implements DrawerMenuAdapter.DrawerMenuClickListener {
    protected DrawerLayout drawerLayout;
    private DrawerMenuAdapter drawerMenuAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base_admin);
        initDrawer();
    }

    protected void setContentLayout(@LayoutRes int layoutRes) {
        try {
            // Inflate content directly into the container
            ViewGroup container = findViewById(R.id.adminContentFrame);
            if (container != null) {
                container.removeAllViews();
                LayoutInflater.from(this).inflate(layoutRes, container, true);
                
                ImageView menuButton = container.findViewById(R.id.menuButton);
                if (menuButton != null) {
                    menuButton.setOnClickListener(v -> {
                        if (drawerLayout != null) {
                            drawerLayout.openDrawer(GravityCompat.START);
                        }
                    });
                }
            }
        } catch (Exception e) {
            android.util.Log.e("BaseAdminActivity", "Error setting content layout", e);
            android.widget.Toast.makeText(this, "Error loading page", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void initDrawer() {
        drawerLayout = findViewById(R.id.drawerLayout);
        RecyclerView drawerMenuRecyclerView = findViewById(R.id.drawerMenuRecyclerView);
        ImageView closeDrawer = findViewById(R.id.closeDrawer);
        LinearLayout logoutButton = findViewById(R.id.logoutButton);

        List<DrawerMenuItem> menuItems = new ArrayList<>();
        menuItems.add(new DrawerMenuItem("Dashboard", R.drawable.ic_dashboard, 0));
        menuItems.add(new DrawerMenuItem("Services", R.drawable.ic_service, 1));
        menuItems.add(new DrawerMenuItem("Bookings", R.drawable.ic_bookings, 2));
        menuItems.add(new DrawerMenuItem("Users", R.drawable.ic_users, 3));
        menuItems.add(new DrawerMenuItem("AI Tools", R.drawable.ic_ai_tools, 4));
        menuItems.add(new DrawerMenuItem("Notifications", R.drawable.ic_notifications, 5));
        menuItems.add(new DrawerMenuItem("Contact Requests", R.drawable.ic_contact_requests, 6));
        menuItems.add(new DrawerMenuItem("Profile", R.drawable.ic_person, 7));
        menuItems.get(0).setActive(true);

        drawerMenuAdapter = new DrawerMenuAdapter(this);
        drawerMenuRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        drawerMenuRecyclerView.setAdapter(drawerMenuAdapter);
        drawerMenuAdapter.setMenuItems(menuItems);

        if (closeDrawer != null) closeDrawer.setOnClickListener(v -> drawerLayout.closeDrawer(GravityCompat.START));
        if (logoutButton != null) logoutButton.setOnClickListener(v -> {
            startActivity(new Intent(BaseAdminActivity.this, MainActivity.class));
            finish();
        });
    }

    @Override
    public void onMenuItemClick(DrawerMenuItem item, int position) {
        switch (item.getMenuId()) {
            case 0:
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case 1:
                // open admin services management instead of user-facing services
                startActivity(new Intent(this, AdminServicesActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case 2:
                // open bookings management
                startActivity(new Intent(this, AdminBookingsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case 3:
                // open users management
                startActivity(new Intent(this, AdminUsersActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case 4:
                // open admin AI Tools management
                startActivity(new Intent(this, AdminAiToolsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case 5:
                startActivity(new Intent(this, AdminNotificationsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case 6:
                startActivity(new Intent(this, AdminContactRequestsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case 7:
                startActivity(new Intent(this, AdminProfileActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
        }
    }
}
