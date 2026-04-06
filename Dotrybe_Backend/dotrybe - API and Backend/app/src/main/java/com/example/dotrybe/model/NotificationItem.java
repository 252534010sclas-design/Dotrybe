package com.example.dotrybe.model;

public class NotificationItem {
    public String id;
    public String title;
    public String message;
    public long timestamp;
    public boolean read;

    public NotificationItem(){}

    public NotificationItem(String id, String title, String message, long timestamp){
        this.id = id; this.title = title; this.message = message; this.timestamp = timestamp; this.read = false;
    }
}
