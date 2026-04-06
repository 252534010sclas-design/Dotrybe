package com.example.dotrybe.model;

public class UserProfile {
    private String name;
    private String email;
    private String phone;
    private String imageUri;

    public UserProfile(String name, String email, String phone, String imageUri) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.imageUri = imageUri;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}
