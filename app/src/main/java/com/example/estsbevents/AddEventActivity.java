package com.example.estsbevents;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class AddEventActivity extends AppCompatActivity {

    private TextInputEditText editTitle, editDate, editLocation, editDesc;
    private RadioGroup radioGroupType;
    private ImageView imgPreview;
    private MaterialButton btnSave, btnSelectImg;
    private String encodedImage = ""; // String fih tswira
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        databaseReference = FirebaseDatabase.getInstance().getReference("Events");

        editTitle = findViewById(R.id.editEventTitle);
        editDesc = findViewById(R.id.editEventDescription);
        editDate = findViewById(R.id.editEventDate);
        editLocation = findViewById(R.id.editEventLocation);
        radioGroupType = findViewById(R.id.radioGroupType);
        imgPreview = findViewById(R.id.imgEventPreview);
        btnSave = findViewById(R.id.buttonSaveEvent);
        btnSelectImg = findViewById(R.id.btnSelectImage);

        btnSelectImg.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 100);
        });

        btnSave.setOnClickListener(v -> saveEventToDatabase());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            imgPreview.setImageURI(imageUri);
            encodedImage = encodeImage(imageUri); // Convert image to String
        }
    }

    private String encodeImage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            // N-compressiw tswira bach matkonch tqila bzaf
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
            byte[] bytes = baos.toByteArray();
            return Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            return "";
        }
    }

    private void saveEventToDatabase() {
        String title = editTitle.getText().toString().trim();
        String desc = editDesc.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String type = (radioGroupType.getCheckedRadioButtonId() == R.id.radioClub) ? "Club" : "General";

        if (title.isEmpty() || encodedImage.isEmpty()) {
            Toast.makeText(this, "Titre et Image obligatoires !", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = databaseReference.push().getKey();
        // Hna kankhelliw imageUrl fiha dak l-String dyal tswira
        Event newEvent = new Event(id, title, date, location, type, desc, encodedImage);

        if (id != null) {
            databaseReference.child(id).setValue(newEvent).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Événement publié (Base64) !", Toast.LENGTH_SHORT).show();
                finish();
            }).addOnFailureListener(e -> Toast.makeText(this, "Erreur Database", Toast.LENGTH_SHORT).show());
        }
    }
}