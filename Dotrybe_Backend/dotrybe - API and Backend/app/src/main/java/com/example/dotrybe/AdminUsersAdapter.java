package com.example.dotrybe;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.AdminUser;

import java.util.List;

/**
 * RecyclerView Adapter for displaying users in admin list
 * Displays user info from the API response
 */
public class AdminUsersAdapter extends RecyclerView.Adapter<AdminUsersAdapter.ViewHolder> {

    public interface Callback {
        void onView(AdminUser user);
    }

    private List<AdminUser> users;
    private Callback callback;

    public AdminUsersAdapter(List<AdminUser> users, Callback callback) {
        this.users = users;
        this.callback = callback;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminUser user = users.get(position);

        // Bind user data
        holder.userName.setText(user.getName() != null ? user.getName() : "-");
        holder.userEmail.setText(user.getEmail() != null ? user.getEmail() : "-");
        holder.userPhone.setText(user.getPhone() != null ? user.getPhone() : "-");

        // Display status with color
        String status = user.getStatus();
        holder.userStatus.setText(status != null ? status : "-");

        if ("active".equalsIgnoreCase(status)) {
            holder.userStatus.setTextColor(Color.parseColor("#10B981")); // Green
        } else if ("blocked".equalsIgnoreCase(status)) {
            holder.userStatus.setTextColor(Color.parseColor("#EF4444")); // Red
        } else {
            holder.userStatus.setTextColor(Color.parseColor("#6B7280")); // Gray
        }

        // Set bookings count
        holder.userBookings.setText(user.getTotalBookings() + " bookings");

        // View button click
        holder.viewButton.setOnClickListener(v -> {
            if (callback != null) {
                callback.onView(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return users != null ? users.size() : 0;
    }

    /**
     * ViewHolder for user item
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userName;
        TextView userEmail;
        TextView userPhone;
        TextView userStatus;
        TextView userBookings;
        ImageButton viewButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.userName);
            userEmail = itemView.findViewById(R.id.userEmail);
            userPhone = itemView.findViewById(R.id.userPhone);
            userStatus = itemView.findViewById(R.id.userStatus);
            userBookings = itemView.findViewById(R.id.userBookings);
            viewButton = itemView.findViewById(R.id.actionView);
        }
    }
}
