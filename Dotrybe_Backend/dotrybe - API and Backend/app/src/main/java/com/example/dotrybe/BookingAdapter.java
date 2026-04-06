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

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private List<Booking> bookings = new ArrayList<>();

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings != null ? bookings : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.bookingIdView.setText(booking.getBookingId());
        holder.serviceNameView.setText(booking.getServiceName());
        holder.userNameView.setText(booking.getUserName());
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView bookingIdView;
        TextView serviceNameView;
        TextView userNameView;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            bookingIdView = itemView.findViewById(R.id.bookingId);
            serviceNameView = itemView.findViewById(R.id.serviceName);
            userNameView = itemView.findViewById(R.id.userName);
        }
    }
}
