package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "enrollments")
public class EnrollmentEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long userId;
    public long courseId;
    public long enrolledAt;
    public boolean isActive;

    public EnrollmentEntity() {}

    public EnrollmentEntity(long userId, long courseId) {
        this.userId = userId;
        this.courseId = courseId;
        this.enrolledAt = System.currentTimeMillis();
        this.isActive = true;
    }
}
