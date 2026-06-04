package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "quizzes",
        foreignKeys = @ForeignKey(entity = ModuleEntity.class,
                parentColumns = "id",
                childColumns = "moduleId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("moduleId")})
public class QuizEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long moduleId;
    public String title;

    public QuizEntity() {}
}
