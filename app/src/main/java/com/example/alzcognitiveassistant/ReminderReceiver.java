package com.example.alzcognitiveassistant;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import java.util.Locale;

public class ReminderReceiver extends BroadcastReceiver {

    private TextToSpeech tts;

    @Override
    public void onReceive(Context context, Intent intent) {
        String eventTitle = intent.getStringExtra("eventTitle");

        // Initialize TextToSpeech engine
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US); // Set the language
                // Announce the event reminder
                tts.speak("Reminder: " + eventTitle, TextToSpeech.QUEUE_FLUSH, null, null);
            } else {
                Toast.makeText(context, "Text-to-Speech initialization failed!", Toast.LENGTH_SHORT).show();
            }
        });

        // Toast for feedback
        Toast.makeText(context, "Reminder: " + eventTitle, Toast.LENGTH_LONG).show();
    }

    // Optional cleanup (not needed in your case but good practice)
    public void shutdownTTS() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
 }
}
}
