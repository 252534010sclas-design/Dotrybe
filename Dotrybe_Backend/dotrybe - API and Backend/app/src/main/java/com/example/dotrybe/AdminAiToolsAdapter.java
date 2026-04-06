package com.example.dotrybe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.AiTool;

import java.util.List;

public class AdminAiToolsAdapter extends RecyclerView.Adapter<AdminAiToolsAdapter.VH> {

    public interface Listener { void onRemove(int position); }

    private Context ctx;
    private List<AiTool> items;
    private Listener listener;

    public AdminAiToolsAdapter(Context ctx, List<AiTool> items, Listener listener){
        this.ctx = ctx; this.items = items; this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_ai_tool, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        AiTool t = items.get(position);
        holder.title.setText(t.title);
        holder.desc.setText(t.description);
        if(t.imageRes != 0) holder.image.setImageResource(t.imageRes);
        else holder.image.setImageResource(R.mipmap.ic_launcher_round);

        holder.remove.setOnClickListener(v -> {
            if(listener!=null) listener.onRemove(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder{
        ImageView image; TextView title, desc; ImageButton remove;
        VH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.toolImage);
            title = itemView.findViewById(R.id.toolTitle);
            desc = itemView.findViewById(R.id.toolDesc);
            remove = itemView.findViewById(R.id.removeBtn);
        }
    }
}
