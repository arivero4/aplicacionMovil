package com.example.proyecto.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Quiz implements Serializable {
    @SerializedName("id")
    private Long id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("questions")
    private List<Question> questions;

    public Quiz(Long id, String title, List<Question> questions) {
        this.id = id;
        this.title = title;
        this.questions = questions;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public List<Question> getQuestions() { return questions; }
}
