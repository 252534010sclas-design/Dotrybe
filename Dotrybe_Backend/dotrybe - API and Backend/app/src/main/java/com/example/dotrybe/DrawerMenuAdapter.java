package com.example.dotrybe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dotrybe.model.DrawerMenuItem;
import java.util.ArrayList;
import java.util.List;

public class DrawerMenuAdapter extends RecyclerView.Adapter<DrawerMenuAdapter.MenuViewHolder> {
    private List<DrawerMenuItem> menuItems = new ArrayList<>();
    private DrawerMenuClickListener clickListener;

    public interface DrawerMenuClickListener {
        void onMenuItemClick(DrawerMenuItem item, int position);
    }

    public DrawerMenuAdapter(DrawerMenuClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setMenuItems(List<DrawerMenuItem> items) {
        this.menuItems = items;
        notifyDataSetChanged();
    }

    public void setActiveItem(int position) {
        for (int i = 0; i < menuItems.size(); i++) {
            menuItems.get(i).setActive(i == position);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_drawer_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        DrawerMenuItem item = menuItems.get(position);
        holder.menuItemTitle.setText(item.getTitle());
        holder.menuItemIcon.setImageResource(item.getIconRes());

        if (item.isActive()) {
            holder.activeIndicator.setVisibility(View.VISIBLE);
            holder.menuItemTitle.setTextColor(0xFF4F46E5);
            holder.menuItemIcon.setColorFilter(0xFF4F46E5);
        } else {
            holder.activeIndicator.setVisibility(View.GONE);
            holder.menuItemTitle.setTextColor(0xFF111827);
            holder.menuItemIcon.setColorFilter(0xFF6B7280);
        }

        holder.itemView.setOnClickListener(v -> {
            setActiveItem(position);
            if (clickListener != null) {
                clickListener.onMenuItemClick(item, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        ImageView menuItemIcon;
        TextView menuItemTitle;
        View activeIndicator;

        MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            menuItemIcon = itemView.findViewById(R.id.menuItemIcon);
            menuItemTitle = itemView.findViewById(R.id.menuItemTitle);
            activeIndicator = itemView.findViewById(R.id.activeIndicator);
        }
    }
}
