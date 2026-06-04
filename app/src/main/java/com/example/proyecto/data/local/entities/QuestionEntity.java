package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions",
        foreignKeys = @ForeignKey(entity = QuizEntity.class,
                parentColumns = "id",
                childColumns = "quizId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("quizId")})
public class QuestionEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long quizId;
    public String text;
    public String codeSnippet;   // Fragmento de código (null si es solo teoría)
    public String type;          // "THEORY" o "PRACTICE"
    public int orderNumber;

    public QuestionEntity() {}
}
