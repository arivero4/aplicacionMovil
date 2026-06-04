package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "modules",
        foreignKeys = @ForeignKey(entity = CourseEntity.class,
                parentColumns = "id",
                childColumns = "courseId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("courseId")})
public class ModuleEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long courseId;
    public String title;
    public String description;
    public int orderNumber;
    public boolean isCompleted;

    public ModuleEntity() {}
}
