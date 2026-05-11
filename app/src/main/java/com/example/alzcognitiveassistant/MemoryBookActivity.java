package com.example.alzcognitiveassistant;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class MemoryBookActivity extends AppCompatActivity {
    private MemoryBookAdapter adapter;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memory_book);

        RecyclerView rv = findViewById(R.id.peopleRecycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MemoryBookAdapter();
        rv.setAdapter(adapter);

        FirebaseFirestore.getInstance().collection("people")
                .get()
                .addOnSuccessListener(qs -> {
                    List<Person> people = new ArrayList<>();
                    for (DocumentSnapshot doc : qs) {
                        Person p = doc.toObject(Person.class);
                        if (p != null) people.add(p);
                    }
                    adapter.setPeopleList(people);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load people", Toast.LENGTH_SHORT).show());
}
}
