package com.example.estsbevents;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class EventDetailActivity extends AppCompatActivity {

    // 1. Defini had les variables hna bach l'7morya t-7iyed
    private String eventId, myUid, myName = "Anonyme";
    private DatabaseReference commentsRef, likesRef;
    private List<Comment> commentList;
    private CommentAdapter commentAdapter;
    private EditText editComment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        // 2. Initialisation
        eventId = getIntent().getStringExtra("eventId");
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        commentsRef = FirebaseDatabase.getInstance().getReference("Comments").child(eventId);
        likesRef = FirebaseDatabase.getInstance().getReference("Likes").child(eventId);

        // UI Binding
        ImageView img = findViewById(R.id.detailImage);
        TextView title = findViewById(R.id.detailTitle);
        TextView desc = findViewById(R.id.detailDescription);
        MaterialButton btnLike = findViewById(R.id.btnLike);
        editComment = findViewById(R.id.editCommentInput);
        ImageButton btnSend = findViewById(R.id.btnSendComment);
        RecyclerView recycler = findViewById(R.id.recyclerComments);

        // Setup RecyclerView
        recycler.setLayoutManager(new LinearLayoutManager(this));
        commentList = new ArrayList<>();
        commentAdapter = new CommentAdapter(commentList, eventId);
        recycler.setAdapter(commentAdapter);

        // Load Data (Title & Desc)
        title.setText(getIntent().getStringExtra("title"));
        desc.setText(getIntent().getStringExtra("desc"));

        // Handle Base64 Image
        String imgData = getIntent().getStringExtra("image");
        if (imgData != null && imgData.length() > 200) {
            byte[] bytes = Base64.decode(imgData, Base64.DEFAULT);
            img.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.length));
        }

        // Fetch User Name for comments
        FirebaseDatabase.getInstance().getReference("Users").child(myUid).child("name")
                .get().addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) myName = snapshot.getValue(String.class);
                });

        // 3. Logic dyal Likes
        likesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                btnLike.setText("Like (" + snapshot.getChildrenCount() + ")");
                btnLike.setIconResource(snapshot.hasChild(myUid) ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        btnLike.setOnClickListener(v -> {
            likesRef.child(myUid).get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) likesRef.child(myUid).removeValue();
                else likesRef.child(myUid).setValue(true);
            });
        });

        // 4. Logic dyal Comments (Read)
        commentsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                commentList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Comment c = ds.getValue(Comment.class);
                    if (c != null) commentList.add(c);
                }
                commentAdapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 5. Logic dyal Send Comment
        btnSend.setOnClickListener(v -> {
            String txt = editComment.getText().toString().trim();
            if (!txt.isEmpty()) {
                String cId = commentsRef.push().getKey();
                Comment newComment = new Comment(cId, myUid, myName, txt);
                commentsRef.child(cId).setValue(newComment).addOnSuccessListener(aVoid -> {
                    editComment.setText("");
                });
            }
        });
    }
}