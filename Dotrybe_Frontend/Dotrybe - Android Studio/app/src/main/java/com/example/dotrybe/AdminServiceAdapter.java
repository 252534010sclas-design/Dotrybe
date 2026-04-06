package com.example.dotrybe;

import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.Service;

import java.util.List;

public class AdminServiceAdapter extends RecyclerView.Adapter<AdminServiceAdapter.ViewHolder> {

    public interface Callback {
        void onEdit(int position);
        void onDelete(int position);
    }

    private List<Service> services;
    private Callback callback;
    private Context ctx;

    public AdminServiceAdapter(Context ctx, List<Service> services, Callback callback) {
        this.ctx = ctx;
        this.services = services;
        this.callback = callback;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_service, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Service s = services.get(position);
        holder.title.setText(s.getTitle());
        holder.description.setText(s.getDescription());
        
        // Display image - prioritize URI over drawable resource
        if (s.getImageUri() != null) {
            // load remote image in background
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
            new Thread(() -> {
                try {
                    java.net.URL u = new java.net.URL(s.getImageUri().toString());
                    java.net.HttpURLConnection conn = (java.net.HttpURLConnection) u.openConnection();
                    conn.setDoInput(true);
                    conn.connect();
                    java.io.InputStream is = conn.getInputStream();
                    android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeStream(is);
                    is.close();
                    if (bmp != null) holder.image.post(() -> holder.image.setImageBitmap(bmp));
                } catch (Exception e) {
                    holder.image.post(() -> {
                        if (s.getImageResource() != 0) holder.image.setImageResource(s.getImageResource());
                        else holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
                    });
                }
            }).start();
        } else if (s.getImageResource() != 0) {
            holder.image.setImageResource(s.getImageResource());
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.editBtn.setOnClickListener(v -> {
            if (callback != null) callback.onEdit(position);
        });

        holder.deleteBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(ctx)
                    .setTitle("Delete Service")
                    .setMessage("Are you sure you want to delete this service?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        if (callback != null) callback.onDelete(position);
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title;
        TextView description;
        ImageButton editBtn;
        ImageButton deleteBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.serviceImage);
            title = itemView.findViewById(R.id.serviceTitle);
            description = itemView.findViewById(R.id.serviceDescription);
            editBtn = itemView.findViewById(R.id.actionEdit);
            deleteBtn = itemView.findViewById(R.id.actionDelete);
        }
    }
}
        