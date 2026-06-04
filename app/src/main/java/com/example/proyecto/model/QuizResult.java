package com.example.proyecto.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class QuizResult implements Serializable {
    @SerializedName("quizTitle")
    private String quizTitle;
    
    @SerializedName("score")
    private double score;
    
    @SerializedName("date")
    private String date;

    public QuizResult(String quizTitle, double score, String date) {
        this.quizTitle = quizTitle;
        this.score = score;
        this.date = date;
    }

    public String getQuizTitle() { return quizTitle; }
    public double getScore() { return score; }
    public String getDate() { return date; }
}
