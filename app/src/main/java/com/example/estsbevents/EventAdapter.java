package com.example.estsbevents;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<Event> eventList;

    public EventAdapter(List<Event> eventList) {
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);

        holder.textTitle.setText(event.getTitle());
        holder.textDate.setText(event.getDate());
        holder.textLocation.setText(event.getLocation());

        // --- Logic dyal t-sawer (Base64 or URL) ---
        String imgData = event.getImageUrl();
        if (imgData != null && !imgData.isEmpty()) {
            if (imgData.length() > 500) {
                // String twil bzaf = Base64 (Tswira dakhil Database)
                try {
                    byte[] decodedString = Base64.decode(imgData, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    holder.imgEvent.setImageBitmap(decodedByte);
                } catch (Exception e) {
                    holder.imgEvent.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                // String sghir = Normal URL (Link)
                Glide.with(holder.itemView.getContext())
                        .load(imgData)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(holder.imgEvent);
            }
        }

        // Click to open details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), EventDetailActivity.class);
            intent.putExtra("eventId", event.getId());
            intent.putExtra("title", event.getTitle());
            intent.putExtra("desc", event.getDescription());
            intent.putExtra("image", event.getImageUrl()); // We pass the string (URL or Base64)
            v.getContext().startActivity(intent);
        });

        // Long click to delete (Admin only)
        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Supprimer")
                    .setMessage("Supprimer cet événement ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        FirebaseDatabase.getInstance().getReference("Events")
                                .child(event.getId()).removeValue();
                    })
                    .setNegativeButton("Non", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textDate, textLocation;
        ImageView imgEvent;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textEventTitle);
            textDate = itemView.findViewById(R.id.textEventDate);
            textLocation = itemView.findViewById(R.id.textEventLocation);
            imgEvent = itemView.findViewById(R.id.imgEvent);
        }
    }
}