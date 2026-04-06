package com.example.dotrybe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.NotificationItem;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.VH> {

    private List<NotificationItem> items;

    public NotificationsAdapter(List<NotificationItem> items){ this.items = items; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        NotificationItem n = items.get(position);
        holder.title.setText(n.title);
        holder.message.setText(n.message);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder{
        TextView title, message;
        VH(@NonNull View v){
            super(v);
            title = v.findViewById(R.id.notifTitle);
            message = v.findViewById(R.id.notifMessage);
        }
    }
}
