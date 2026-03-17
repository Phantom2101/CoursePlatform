package com.example.courseplatform.models;

public class Lesson {

    private String id;
    private String title;
    private String description;
    private String videoUrl;
    private int order;
    private String thumbnailUrl;


    public Lesson(){}

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getVideoUrl() { return videoUrl; }
    public int getOrder() { return order; }
    public String getThumbnailUrl() {return thumbnailUrl;}

    public void setId(String id) { this.id = id; }
}