package com.example.estsbevents;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProfileActivity extends AppCompatActivity {

    private ShapeableImageView imgProfile;
    private TextInputEditText editName, editEmail, editPass;
    private MaterialButton btnUpdate;
    private String encodedImage = "";
    private DatabaseReference userRef;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { finish(); return; }

        userRef = FirebaseDatabase.getInstance().getReference("Users").child(user.getUid());

        imgProfile = findViewById(R.id.profileImgEdit);
        editName = findViewById(R.id.profileNameEdit);
        editEmail = findViewById(R.id.profileEmailEdit);
        editPass = findViewById(R.id.profilePassEdit);
        btnUpdate = findViewById(R.id.btnUpdateProfile);

        // 1. Load Current Data
        editEmail.setText(user.getEmail());
        userRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                editName.setText(snapshot.child("name").getValue(String.class));
                String img = snapshot.child("profileImage").getValue(String.class);
                if (img != null && img.length() > 500) {
                    decodeAndSetImage(img);
                }
            }
        });

        // 2. Select Image
        imgProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 102);
        });

        // 3. Update Button
        btnUpdate.setOnClickListener(v -> updateAllData());
    }

    private void updateAllData() {
        String newName = editName.getText().toString().trim();
        String newEmail = editEmail.getText().toString().trim();
        String newPass = editPass.getText().toString().trim();

        // Update Name and Image in Database
        userRef.child("name").setValue(newName);
        if (!encodedImage.isEmpty()) {
            userRef.child("profileImage").setValue(encodedImage);
        }

        // Update Email in Auth
        if (!newEmail.equals(user.getEmail())) {
            user.updateEmail(newEmail).addOnCompleteListener(task -> {
                if (task.isSuccessful()) Toast.makeText(this, "Email mis à jour", Toast.LENGTH_SHORT).show();
            });
        }

        // Update Password in Auth
        if (!newPass.isEmpty() && newPass.length() >= 6) {
            user.updatePassword(newPass).addOnCompleteListener(task -> {
                if (task.isSuccessful()) Toast.makeText(this, "Pass mis à jour", Toast.LENGTH_SHORT).show();
            });
        }

        Toast.makeText(this, "Profil mis à jour avec succès !", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 102 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            imgProfile.setImageURI(uri);
            encodeImage(uri);
        }
    }

    private void encodeImage(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 30, baos); // Compress for Base64
            encodedImage = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void decodeAndSetImage(String completeImageData) {
        byte[] decodedString = Base64.decode(completeImageData, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        imgProfile.setImageBitmap(decodedByte);
    }
}