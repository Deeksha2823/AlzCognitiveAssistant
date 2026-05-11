package com.example.alzcognitiveassistant;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;
import android.provider.MediaStore;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class AddPersonActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private EditText personName;
    private ImageView previewImage;
    private Button pickPhotoBtn, savePersonBtn;
    private Uri imageUri;

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_person);

        // ✅ Initialize Firebase
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        auth = FirebaseAuth.getInstance();

        // ✅ Link UI components
        personName = findViewById(R.id.personName);
        previewImage = findViewById(R.id.previewImage);
        pickPhotoBtn = findViewById(R.id.pickPhotoBtn);
        savePersonBtn = findViewById(R.id.savePersonBtn);

        // ✅ Handle photo picking
        pickPhotoBtn.setOnClickListener(v -> openFileChooser());

        // ✅ Handle save
        savePersonBtn.setOnClickListener(v -> savePerson());

        // ✅ Ask for permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 101);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
            }
        }
    }

    // ✅ Open gallery to choose image
    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            previewImage.setImageURI(imageUri);
        }
    }

    // ✅ Save person to Firebase
    private void savePerson() {
        String name = personName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri == null) {
            Toast.makeText(this, "Please pick a photo", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Upload image to Firebase Storage
        StorageReference storageRef = storage.getReference("memory_book_images")
                .child(System.currentTimeMillis() + ".jpg");

        storageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> saveToFirestore(name, uri.toString())))
                .addOnFailureListener(e ->
                        Toast.makeText(AddPersonActivity.this,
                                "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // ✅ Save metadata in Firestore
    private void saveToFirestore(String name, String imageUrl) {
        String userId = auth.getCurrentUser() != null
                ? auth.getCurrentUser().getUid()
                : "guest";

        Map<String, Object> person = new HashMap<>();
        person.put("name", name);
        person.put("imageUrl", imageUrl);
        person.put("timestamp", System.currentTimeMillis());

        db.collection("users").document(userId)
                .collection("memory_book")
                .add(person)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Person saved successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
}
}
