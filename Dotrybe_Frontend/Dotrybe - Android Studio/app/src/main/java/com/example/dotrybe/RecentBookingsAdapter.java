package com.example.dotrybe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dotrybe.model.Booking;
import java.util.ArrayList;
import java.util.List;

public class RecentBookingsAdapter extends RecyclerView.Adapter<RecentBookingsAdapter.BookingViewHolder> {
    private List<Booking> bookings = new ArrayList<>();

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings != null ? bookings : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.userName.setText(booking.getUserName());
        holder.serviceName.setText(booking.getServiceName());
        holder.bookingDate.setText(booking.getBookingDate());
        holder.bookingStatus.setText(booking.getStatus() != null ? booking.getStatus() : "pending");
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView userName, serviceName, bookingDate, bookingStatus;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.userName);
            serviceName = itemView.findViewById(R.id.serviceName);
            bookingDate = itemView.findViewById(R.id.bookingDate);
            bookingStatus = itemView.findViewById(R.id.bookingStatus);
        }
    }
}
