package com.example.dotrybe.model;

public class AdminUser {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String status; // active, blocked
    private int totalBookings;

    public AdminUser(String id, String name, String email, String phone, String status, int totalBookings) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.totalBookings = totalBookings;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getStatus() { return status; }
    public int getTotalBookings() { return totalBookings; }

    public void setStatus(String status) { this.status = status; }
}
