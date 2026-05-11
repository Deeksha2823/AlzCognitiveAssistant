package com.example.alzcognitiveassistant;

public class Event {

    private String title;
    private long timeMillis;

    // Empty constructor required for Firestore to map data
    public Event() {}

    // Constructor
    public Event(String title, long timeMillis) {
        this.title = title;
        this.timeMillis = timeMillis;
    }

    public String getTitle() {
        return title;
    }

    public long getTimeMillis() {
        return timeMillis;
}
}
