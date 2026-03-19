package com.example.estsbevents;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EventAdapter eventAdapter;
    private List<Event> allEventsList;
    private List<Event> filteredEventsList;
    private FloatingActionButton fabAddEvent;
    private TextView txtWelcome;
    private ImageView mainProfileImg, btnLogout;
    private FirebaseAuth mAuth;
    private String currentType = "General";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        // 1. Check if user is logged in
        if (user == null) {
            goToLogin();
            return;
        }

        txtWelcome = findViewById(R.id.txtWelcome);
        mainProfileImg = findViewById(R.id.mainProfileImg);
        btnLogout = findViewById(R.id.btnLogout);
        recyclerView = findViewById(R.id.recyclerViewEvents);
        fabAddEvent = findViewById(R.id.fabAddEvent);
        TabLayout tabLayout = findViewById(R.id.tabLayout);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        allEventsList = new ArrayList<>();
        filteredEventsList = new ArrayList<>();
        eventAdapter = new EventAdapter(filteredEventsList);
        recyclerView.setAdapter(eventAdapter);

        // 2. Profile Click
        mainProfileImg.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        txtWelcome.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        // 3. LOGOUT LOGIC (The core of Solution 2)
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut(); // Delete session from Firebase
            Toast.makeText(MainActivity.this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            goToLogin();
        });

        loadData(user.getUid());

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentType = (tab.getPosition() == 0) ? "General" : "Club";
                filterEvents();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        fabAddEvent.setOnClickListener(v -> startActivity(new Intent(this, AddEventActivity.class)));
    }

    private void goToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish(); // To prevent coming back with 'Back' button
    }

    private void loadData(String uid) {
        // Real-time user data (Name, Role, Profile Photo)
        FirebaseDatabase.getInstance().getReference("Users").child(uid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String name = snapshot.child("name").getValue(String.class);
                            String role = snapshot.child("role").getValue(String.class);
                            String imgStr = snapshot.child("profileImage").getValue(String.class);

                            txtWelcome.setText("Salut, " + name + " !");
                            fabAddEvent.setVisibility("admin".equals(role) ? View.VISIBLE : View.GONE);

                            if (imgStr != null && imgStr.length() > 200) {
                                byte[] bytes = Base64.decode(imgStr, Base64.DEFAULT);
                                mainProfileImg.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.length));
                            }
                        }
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });

        // Load Events
        FirebaseDatabase.getInstance().getReference("Events").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allEventsList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Event e = ds.getValue(Event.class);
                    if (e != null) allEventsList.add(e);
                }
                filterEvents();
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void filterEvents() {
        filteredEventsList.clear();
        for (Event e : allEventsList) {
            if (currentType.equals(e.getType())) filteredEventsList.add(e);
        }
        eventAdapter.notifyDataSetChanged();
    }
}