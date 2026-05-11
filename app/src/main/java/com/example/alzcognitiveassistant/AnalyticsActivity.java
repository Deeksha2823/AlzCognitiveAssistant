package com.example.alzcognitiveassistant;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AnalyticsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AnalyticsAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        recyclerView = findViewById(R.id.analyticsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AnalyticsAdapter();
        recyclerView.setAdapter(adapter);

        fetchAnalyticsData();
    }

    private void fetchAnalyticsData() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Fetch the events from Firestore (or any other analytics data you need)
        db.collection("events")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Event> eventList = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot) {
                        Event event = doc.toObject(Event.class);
                        eventList.add(event);
                    }
                    adapter.setEventList(eventList);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch events", Toast.LENGTH_SHORT).show();
           });
}
}
