package com.example.alzcognitiveassistant;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase safely (won’t crash if already initialized)
        try { FirebaseApp.initializeApp(this); } catch (Throwable ignored) {}

        // If you don't use Firebase Auth yet, comment the next 3 lines and always go to HomeActivity
        FirebaseUser user = null;
        try { user = FirebaseAuth.getInstance().getCurrentUser(); } catch (Throwable ignored) {}
        Intent next = new Intent(this, (user == null) ? LoginActivity.class : HomeActivity.class);

        startActivity(next);
   finish();
}
}
