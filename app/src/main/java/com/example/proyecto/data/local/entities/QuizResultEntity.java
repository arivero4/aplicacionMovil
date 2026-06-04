package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_results")
public class QuizResultEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;   // a qué estudiante pertenece este resultado
    public long quizId;
    public String quizTitle;
    public double score;
    public long dateTaken;

    public QuizResultEntity() {}
}
