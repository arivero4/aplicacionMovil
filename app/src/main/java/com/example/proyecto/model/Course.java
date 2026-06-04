package com.example.proyecto.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Course implements Serializable {
    @SerializedName("id")
    private Long id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("category")
    private String category;
    
    @SerializedName("instructorName")
    private String instructorName;
    
    @SerializedName("imageUrl")
    private String imageUrl;

    @SerializedName("progress")
    private int progress;

    @SerializedName("isFavorite")
    private boolean isFavorite;

    public Course() {}

    public Course(Long id, String title, String description, String category, String instructorName, String imageUrl, int progress) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.instructorName = instructorName;
        this.imageUrl = imageUrl;
        this.progress = progress;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public String getName() { return title; }
    public void setName(String name) { this.title = name; }
}
