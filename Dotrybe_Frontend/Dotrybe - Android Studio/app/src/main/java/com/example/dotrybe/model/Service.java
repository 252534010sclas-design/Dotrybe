package com.example.dotrybe.model;

import android.net.Uri;

public class Service {
    private int id;
    private int imageResource;
    private Uri imageUri;
    private String title;
    private String description;
    private String duration;
    private String price;

    public Service(int imageResource, String title, String description, String duration, String price) {
        this.id = 0;
        this.imageResource = imageResource;
        this.imageUri = null;
        this.title = title;
        this.description = description;
        this.duration = duration;
        this.price = price;
    }

    public Service(Uri imageUri, String title, String description, String duration, String price) {
        this.id = 0;
        this.imageResource = 0;
        this.imageUri = imageUri;
        this.title = title;
        this.description = description;
        this.duration = duration;
        this.price = price;
    }

    public Service(int imageResource, String title, String description) {
        this.id = 0;
        this.imageResource = imageResource;
        this.imageUri = null;
        this.title = title;
        this.description = description;
    }

    public Service(Uri imageUri, String title, String description) {
        this.id = 0;
        this.imageResource = 0;
        this.imageUri = imageUri;
        this.title = title;
        this.description = description;
    }

    // New constructor used when API returns an id
    public Service(int id, int imageResource, String title, String description) {
        this.id = id;
        this.imageResource = imageResource;
        this.imageUri = null;
        this.title = title;
        this.description = description;
    }

    // Constructor when API returns an image URL
    public Service(int id, String imageUrl, String title, String description) {
        this.id = id;
        this.imageResource = 0;
        this.imageUri = imageUrl != null && !imageUrl.isEmpty() ? Uri.parse(imageUrl) : null;
        this.title = title;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getImageResource() {
        return imageResource;
    }

    public void setImageResource(int imageResource) {
        this.imageResource = imageResource;
    }

    public Uri getImageUri() {
        return imageUri;
    }

    public void setImageUri(Uri imageUri) {
        this.imageUri = imageUri;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDuration() {
        return duration;
    }

    public String getPrice() {
        return price;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public void setPrice(String price) {
        this.price = price;
    }
}
