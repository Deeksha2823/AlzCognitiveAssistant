package com.example.alzcognitiveassistant.core;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String eventTitle = intent.getStringExtra("eventTitle");
        Toast.makeText(context, "Reminder: " + eventTitle, Toast.LENGTH_LONG).show();
    }
}
