package com.example.alzcognitiveassistant;

import android.content.Intent;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    CardView btnMemoryBook, btnAddPerson, btnAnalytics, btnEmergency, btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnMemoryBook = findViewById(R.id.btnMemoryBook);
        btnAddPerson = findViewById(R.id.btnAddPerson);
        btnAnalytics = findViewById(R.id.btnAnalytics);
        btnEmergency = findViewById(R.id.btnEmergency);
        btnProfile = findViewById(R.id.btnProfile);

        btnMemoryBook.setOnClickListener(v ->
                startActivity(new Intent(this, MemoryBookActivity.class)));

        btnAddPerson.setOnClickListener(v ->
                startActivity(new Intent(this, AddPersonActivity.class)));

        btnAnalytics.setOnClickListener(v ->
                startActivity(new Intent(this, AnalyticsActivity.class)));

        btnEmergency.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        CardView addEventCard = findViewById(R.id.btnAddEvent);

        addEventCard.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddEventActivity.class);
            startActivity(intent);
            addEventCard.setAlpha(0f);
            addEventCard.animate().alpha(1f).setDuration(800).start();
        });
}
}
