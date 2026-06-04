package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "courses")
public class CourseEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;        // título del curso
    public String description;
    public String category;
    public String difficulty;
    public String instructorName;
    public String imageUrl;
    public int progress;
    public boolean isFavorite;
    public int completedLessons;
    public int totalLessons;
    public boolean isPublished;
    public long instructorId;
    public int enrollmentCount;

    public CourseEntity() {
        this.isPublished = true;
    }

    @Ignore
    public CourseEntity(String name, String description, String category,
                        String difficulty, String instructorName) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.difficulty = difficulty;
        this.instructorName = instructorName;
        this.progress = 0;
    }
}
