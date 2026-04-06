package com.example.dotrybe;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.ContactRequest;

import java.text.DateFormat;
import java.util.List;

public class ContactRequestsAdapter extends RecyclerView.Adapter<ContactRequestsAdapter.VH> {

    private List<ContactRequest> items;
    private Context ctx;

    public ContactRequestsAdapter(Context ctx, List<ContactRequest> items){ this.ctx = ctx; this.items = items; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact_request_admin, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        ContactRequest r = items.get(position);
        holder.name.setText(r.name);
        holder.email.setText(r.email);
        holder.message.setText(r.message.length()>120? r.message.substring(0,120)+"...": r.message);
        holder.date.setText(DateFormat.getDateTimeInstance().format(r.timestamp>0? new java.util.Date(r.timestamp): new java.util.Date()));
        holder.status.setText(r.status!=null? r.status : "unread");

        holder.viewBtn.setOnClickListener(v -> {
            // show details dialog
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setTitle(r.name);
            b.setMessage("Email: " + r.email + "\n\n" + r.message);
            b.setPositiveButton("Mark replied", (d, which) -> {
                r.status = "replied";
                notifyItemChanged(position);
                d.dismiss();
            });
            b.setNegativeButton("Close", (d, which) -> d.dismiss());
            b.show();
        });

        holder.replyBtn.setOnClickListener(v -> {
            if (r.email == null || r.email.trim().isEmpty()){
                Toast.makeText(ctx, "No recipient email available", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:" + Uri.encode(r.email)));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Re: your message to DoTrybe");
            String body = "\n\n--- Original message ---\n" + r.message;
            intent.putExtra(Intent.EXTRA_TEXT, body);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                ctx.startActivity(Intent.createChooser(intent, "Send email"));
            } catch (Exception ex){
                Toast.makeText(ctx, "No email client found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder{
        TextView name, email, message, date, status; Button viewBtn, replyBtn;
        VH(@NonNull View v){
            super(v);
            name = v.findViewById(R.id.name);
            email = v.findViewById(R.id.email);
            message = v.findViewById(R.id.message);
            date = v.findViewById(R.id.date);
            status = v.findViewById(R.id.status);
            viewBtn = v.findViewById(R.id.viewBtn);
            replyBtn = v.findViewById(R.id.replyBtn);
        }
    }
}
