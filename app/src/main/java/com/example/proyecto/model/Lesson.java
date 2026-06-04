package com.example.proyecto.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Lesson implements Serializable {
    @SerializedName("id")
    private Long id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("videoUrl")
    private String videoUrl;
    
    @SerializedName("pdfUrl")
    private String pdfUrl;
    
    @SerializedName("content")
    private String content;

    public Lesson() {}

    public Lesson(Long id, String title, String videoUrl, String pdfUrl, String content) {
        this.id = id;
        this.title = title;
        this.videoUrl = videoUrl;
        this.pdfUrl = pdfUrl;
        this.content = content;
    }

    private boolean isCompleted;
    private boolean isLocked;

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getVideoUrl() { return videoUrl; }
    public String getPdfUrl() { return pdfUrl; }
    public String getContent() { return content; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }
}
