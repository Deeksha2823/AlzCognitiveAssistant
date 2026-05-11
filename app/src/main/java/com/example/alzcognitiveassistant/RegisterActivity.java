package com.example.alzcognitiveassistant;  // Updated package name

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity; // Use your project-specific R file
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText email, password;
    private Button registerBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();

        // Initialize UI elements
        email = findViewById(R.id.regEmail);
        password = findViewById(R.id.regPassword);
        registerBtn = findViewById(R.id.regButton);

        // Register button click listener
        registerBtn.setOnClickListener(v -> {
            auth.createUserWithEmailAndPassword(
                    email.getText().toString().trim(),
                    password.getText().toString().trim()
            ).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Registered successfully!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(this, "Registration failed!", Toast.LENGTH_SHORT).show();
                }
            });
        })
        ;}
}