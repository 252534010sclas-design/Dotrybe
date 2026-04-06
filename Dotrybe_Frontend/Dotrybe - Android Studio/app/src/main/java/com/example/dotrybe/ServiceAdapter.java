package com.example.dotrybe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.Service;

import java.util.List;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import android.widget.Toast;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder> {

    private List<Service> serviceList;

    public ServiceAdapter(List<Service> serviceList) {
        this.serviceList = serviceList;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = serviceList.get(position);
        // Load image: prefer remote imageUri if available, otherwise use local resource
        Uri imgUri = service.getImageUri();
        if (imgUri != null) {
            // load image in background
            holder.serviceImage.setImageResource(R.drawable.logo); // temporary
            new Thread(() -> {
                try {
                    URL u = new URL(imgUri.toString());
                    HttpURLConnection conn = (HttpURLConnection) u.openConnection();
                    conn.setDoInput(true);
                    conn.connect();
                    InputStream is = conn.getInputStream();
                    Bitmap bmp = BitmapFactory.decodeStream(is);
                    is.close();
                    if (bmp != null) {
                        holder.serviceImage.post(() -> holder.serviceImage.setImageBitmap(bmp));
                    }
                } catch (Exception e) {
                    // fallback to resource
                    holder.serviceImage.post(() -> holder.serviceImage.setImageResource(service.getImageResource() != 0 ? service.getImageResource() : R.drawable.logo));
                }
            }).start();
        } else {
            holder.serviceImage.setImageResource(service.getImageResource() != 0 ? service.getImageResource() : R.drawable.logo);
        }
        holder.serviceTitle.setText(service.getTitle());
        holder.serviceDescription.setText(service.getDescription());
        holder.serviceDuration.setText(service.getDuration());
        holder.servicePrice.setText(service.getPrice());
        
        // Long-press the card to book the service directly from the user services list
        holder.itemView.setOnLongClickListener(v -> {
            android.content.Context ctx = v.getContext();
            android.content.SharedPreferences loginPrefs = ctx.getSharedPreferences(ApiConstants.PREF_NAME, android.content.Context.MODE_PRIVATE);
            int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);
            if (userId > 0) {
                // remote booking
                BookingHelper.bookServiceServer(ctx, userId, service.getId(), service.getTitle(), new BookingHelper.BookingCallback() {
                    @Override
                    public void onSuccess() {
                        if (ctx instanceof android.app.Activity) {
                            ((android.app.Activity) ctx).runOnUiThread(() ->
                                    Toast.makeText(ctx, "Service booked: " + service.getTitle(), Toast.LENGTH_SHORT).show()
                            );
                        }
                    }

                    @Override
                    public void onFailure(String error) {
                        if (ctx instanceof android.app.Activity) {
                            ((android.app.Activity) ctx).runOnUiThread(() ->
                                    Toast.makeText(ctx, "Booking failed: " + error, Toast.LENGTH_SHORT).show()
                            );
                        }
                    }
                });
            } else {
                boolean ok = BookingHelper.bookService(ctx, service.getTitle());
                if (ok) {
                    Toast.makeText(ctx, "Service booked: " + service.getTitle(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ctx, "Failed to book service", Toast.LENGTH_SHORT).show();
                }
            }
            return true;
        });

        // Single tap: only open details (no automatic booking)
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                android.content.Context ctx = v.getContext();
                // Navigate to details - booking happens via the Book Service button only
                android.content.Intent intent = new android.content.Intent(ctx, ServiceDetailActivity.class);
                intent.putExtra(ServiceDetailActivity.EXTRA_NAME, service.getTitle());
                intent.putExtra(ServiceDetailActivity.EXTRA_DESCRIPTION, service.getDescription());
                intent.putExtra(ServiceDetailActivity.EXTRA_IMAGE_RES, service.getImageResource());
                intent.putExtra(ServiceDetailActivity.EXTRA_SERVICE_ID, service.getId());
                if (!(ctx instanceof android.app.Activity)) {
                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                ctx.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return serviceList.size();
    }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        ImageView serviceImage;
        TextView serviceTitle;
        TextView serviceDescription;
        TextView serviceDuration;
        TextView servicePrice;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            serviceImage = itemView.findViewById(R.id.serviceImage);
            serviceTitle = itemView.findViewById(R.id.serviceTitle);
            serviceDescription = itemView.findViewById(R.id.serviceDescription);
            serviceDuration = itemView.findViewById(R.id.serviceDuration);
            servicePrice = itemView.findViewById(R.id.servicePrice);
        }
    }
}
