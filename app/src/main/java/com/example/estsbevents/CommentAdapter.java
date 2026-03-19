package com.example.estsbevents;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentVH> {
    private List<Comment> list;
    private String eventId;
    private String myUid;

    public CommentAdapter(List<Comment> list, String eventId) {
        this.list = list;
        this.eventId = eventId;
        this.myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public CommentVH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        // simple_list_item_2 fih 2 dyal les TextViews (text1 w text2) m9adin mn Android
        View v = LayoutInflater.from(p.getContext()).inflate(android.R.layout.simple_list_item_2, p, false);
        return new CommentVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentVH holder, int pos) {
        Comment c = list.get(pos);
        holder.t1.setText(c.userName); // Smiyt l'user
        holder.t2.setText(c.text);     // L'commentaire

        // Long click bach l'user i-mse7 l'commentaire dyalu
        holder.itemView.setOnLongClickListener(v -> {
            if (c.userId.equals(myUid)) {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Supprimer")
                        .setMessage("Supprimer ce commentaire ?")
                        .setPositiveButton("Oui", (dialog, id) -> {
                            FirebaseDatabase.getInstance().getReference("Comments")
                                    .child(eventId).child(c.commentId).removeValue();
                        })
                        .setNegativeButton("Non", null).show();
            }
            return true;
        });
    }

    @Override public int getItemCount() { return list.size(); }

    static class CommentVH extends RecyclerView.ViewHolder {
        TextView t1, t2;
        public CommentVH(@NonNull View v) {
            super(v);
            t1 = v.findViewById(android.R.id.text1);
            t2 = v.findViewById(android.R.id.text2);
            t1.setTextSize(14);
            t1.setTextColor(v.getContext().getResources().getColor(android.R.color.holo_blue_dark));
            t2.setTextSize(16);
            t2.setPadding(0, 5, 0, 10);
        }
    }
}