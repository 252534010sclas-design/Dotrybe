package com.example.dotrybe.model;

public class AiTool {
    public String id;
    public String title;
    public String description;
    public int imageRes; // resource id, 0 if none

    public AiTool(){}

    public AiTool(String id, String title, String description, int imageRes){
        this.id = id;
        this.title = title;
        this.description = description;
        this.imageRes = imageRes;
    }
}
