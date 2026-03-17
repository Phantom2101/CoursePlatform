package com.example.courseplatform.models;

public class Course {

    private String id;
    private String title;
    private String instructor;
    private String description;
    private String thumbnailUrl;

    public Course(){}

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getInstructor() {
        return instructor;
    }

    public String getDescription() {
        return description;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setId(String id) {
        this.id = id;
    }
}
