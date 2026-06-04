package com.example.proyecto.data.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "announcements")
public class AnnouncementEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long courseId;
    public long instructorId;
    public String title;
    public String content;
    public long createdAt;
    public boolean isRead;

    public AnnouncementEntity() {}

    public AnnouncementEntity(long courseId, long instructorId, String title, String content) {
        this.courseId = courseId;
        this.instructorId = instructorId;
        this.title = title;
        this.content = content;
        this.createdAt = System.currentTimeMillis();
        this.isRead = false;
    }
}
