package com.example.estsbevents;

public class Event {
    private String id;
    private String title;
    private String date;
    private String location;
    private String type;
    private String description;
    private String imageUrl;

    // Required empty constructor for Firebase
    public Event() {}

    public Event(String id, String title, String date, String location, String type, String description, String imageUrl) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.location = location;
        this.type = type;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
}