package com.example.alzcognitiveassistant;

public class Person {
    public String name;
    public String photoUrl;
    public String createdBy;

    // Empty constructor required for Firestore
    public Person() { }

    // Constructor with fields
    public Person(String name, String photoUrl, String createdBy) {
        this.name = name;
        this.photoUrl = photoUrl;
        this.createdBy = createdBy;
}
}
