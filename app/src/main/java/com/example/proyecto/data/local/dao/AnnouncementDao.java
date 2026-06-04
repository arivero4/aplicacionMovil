package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyecto.data.local.entities.AnnouncementEntity;

import java.util.List;

@Dao
public interface AnnouncementDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertAnnouncement(AnnouncementEntity announcement);

    @Query("SELECT * FROM announcements WHERE courseId = :courseId ORDER BY createdAt DESC")
    List<AnnouncementEntity> getAnnouncementsByCourse(long courseId);

    @Query("DELETE FROM announcements WHERE id = :id")
    void deleteAnnouncement(long id);

    @Query("UPDATE announcements SET isRead = 1 WHERE id = :id")
    void markAsRead(long id);

    @Query("SELECT COUNT(*) FROM announcements WHERE courseId = :courseId AND isRead = 0")
    int getUnreadCount(long courseId);

    @Query("SELECT * FROM announcements WHERE instructorId = :instructorId ORDER BY createdAt DESC")
    List<AnnouncementEntity> getAnnouncementsByInstructor(long instructorId);
}
