package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "options",
        foreignKeys = @ForeignKey(entity = QuestionEntity.class,
                parentColumns = "id",
                childColumns = "questionId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("questionId")})
public class OptionEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long questionId;
    public String text;
    public boolean isCorrect;

    public OptionEntity() {}
}
