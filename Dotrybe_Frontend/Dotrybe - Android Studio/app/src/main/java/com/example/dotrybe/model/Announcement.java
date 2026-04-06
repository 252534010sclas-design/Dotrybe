package com.example.dotrybe.model;

public class Announcement {
    public String id;
    public String title;
    public String description;
    public long timestamp;
    public String audience; // e.g., "All Users"

    public Announcement(){}

    public Announcement(String id, String title, String description, long timestamp, String audience){
        this.id = id; this.title = title; this.description = description;
        this.timestamp = timestamp; this.audience = audience;
    }
}
