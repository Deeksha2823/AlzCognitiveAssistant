package com.example.alzcognitiveassistant;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import android.os.Build;

public class AddEventActivity extends AppCompatActivity {

    private EditText title;
    private TimePicker timePicker;
    private Button saveBtn;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        title = findViewById(R.id.eventTitle);
        timePicker = findViewById(R.id.timePicker);
        timePicker.setIs24HourView(true);
        saveBtn = findViewById(R.id.saveEventBtn);

        // Initialize Text-to-Speech
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
            }
        });

        saveBtn.setOnClickListener(v -> {
            String eventTitle = title.getText().toString().trim();
            int hour = timePicker.getHour();
            int minute = timePicker.getMinute();

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            long triggerTime = calendar.getTimeInMillis();

            // If the event time is in the past, set it for the next day
            if (triggerTime < System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
                triggerTime = calendar.getTimeInMillis();
            }

            // Save event to Firestore
            saveEventToFirestore(eventTitle, triggerTime);

            // Set the reminder alarm
            setReminderAlarm(triggerTime, eventTitle);

            // Save event to Firestore (again for redundancy)
            Map<String, Object> event = new HashMap<>();
            event.put("title", eventTitle);
            event.put("timeMillis", triggerTime);
            event.put("ownerUid", FirebaseAuth.getInstance().getCurrentUser().getUid());

            FirebaseFirestore.getInstance().collection("events")
                    .add(event)
                    .addOnSuccessListener(doc -> Toast.makeText(this, "Event saved!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to save event", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    private void saveEventToFirestore(String eventTitle, long triggerTime) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Map<String, Object> event = new HashMap<>();
        event.put("title", eventTitle);
        event.put("timeMillis", triggerTime);
        event.put("userId", userId);

        db.collection("events").add(event).addOnSuccessListener(docRef -> {
            Toast.makeText(this, "Event saved!", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to save event", Toast.LENGTH_SHORT).show();
        });
    }

    private void setReminderAlarm(long triggerTime, String eventTitle) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("eventTitle", eventTitle);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            // ✅ Android 12+ check
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                    Toast.makeText(this, "Reminder set!", Toast.LENGTH_SHORT).show();
                } else {
                    // Ask the user to enable exact alarms in system settings
                    Intent settingsIntent = new Intent(
                            android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(settingsIntent);
                    Toast.makeText(this,
                            "Please enable Exact Alarm permission for reminders.",
                            Toast.LENGTH_LONG).show();
                }
            } else {
                // ✅ For older Android versions
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
                Toast.makeText(this, "Reminder set!", Toast.LENGTH_SHORT).show();
 }
}}
}

