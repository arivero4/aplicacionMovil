package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "user_lesson_progress",
        primaryKeys = {"userId", "lessonId"},
        foreignKeys = {
                @ForeignKey(entity = UserEntity.class,
                        parentColumns = "id",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = LessonEntity.class,
                        parentColumns = "id",
                        childColumns = "lessonId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("userId"),
                @Index("lessonId")
        })
public class UserLessonProgress {
    public long userId;
    public long lessonId;
    public boolean isCompleted;
    public long completedAt;

    public UserLessonProgress() {}

    public UserLessonProgress(long userId, long lessonId) {
        this.userId = userId;
        this.lessonId = lessonId;
        this.isCompleted = true;
        this.completedAt = System.currentTimeMillis();
    }
}
