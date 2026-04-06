package com.example.dotrybe.model;

public class ContactRequest {
    public String id;
    public String name;
    public String email;
    public String message;
    public long timestamp;
    public String status; // unread, replied

    public ContactRequest(){}

    public ContactRequest(String id, String name, String email, String message, long timestamp){
        this.id = id; this.name = name; this.email = email; this.message = message; this.timestamp = timestamp; this.status = "unread";
    }
}
