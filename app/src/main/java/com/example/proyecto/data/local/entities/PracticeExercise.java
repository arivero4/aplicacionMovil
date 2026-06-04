package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "practice_exercises",
        foreignKeys = @ForeignKey(entity = LessonEntity.class,
                parentColumns = "id",
                childColumns = "lessonId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("lessonId")})
public class PracticeExercise {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long lessonId;
    public String title;
    public String instructions;   // Qué debe hacer el estudiante
    public String codeExample;    // Código de ejemplo o plantilla
    public String expectedOutput; // Qué se espera como resultado
    public String explanation;    // Explicación de la solución
    public String hint;           // Pista si no sabe
    public int difficulty;        // 1=fácil, 2=medio, 3=difícil
    public int orderNumber;

    public PracticeExercise() {}
}
