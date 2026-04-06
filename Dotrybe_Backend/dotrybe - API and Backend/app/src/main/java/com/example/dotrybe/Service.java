package com.example.dotrybe;

public class Service {
    private String name;
    private String description;
    private double price;
    private String duration;
    private int imageResId;

    public Service(String name, String description, double price, String duration, int imageResId) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.duration = duration;
        this.imageResId = imageResId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public int getImageResId() {
        return imageResId;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }
}
