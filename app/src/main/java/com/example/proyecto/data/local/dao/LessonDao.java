package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.proyecto.data.local.entities.LessonEntity;

import java.util.List;

@Dao
public interface LessonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertLesson(LessonEntity lesson);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertLessons(List<LessonEntity> lessons);

    @Update
    void updateLesson(LessonEntity lesson);

    @Query("SELECT * FROM lessons WHERE moduleId = :moduleId ORDER BY orderNumber ASC")
    List<LessonEntity> getLessonsByModule(long moduleId);

    @Query("UPDATE lessons SET isCompleted = 1 WHERE id = :lessonId")
    void markAsCompleted(long lessonId);

    @Query("SELECT COUNT(*) FROM lessons")
    int getLessonCount();

    @Query("SELECT COUNT(*) FROM lessons WHERE moduleId IN (SELECT id FROM modules WHERE courseId = :courseId)")
    int getTotalLessonsByCourse(long courseId);

    @Query("SELECT COUNT(*) FROM lessons WHERE moduleId IN (SELECT id FROM modules WHERE courseId = :courseId) AND isCompleted = 1")
    int getCompletedLessonsByCourse(long courseId);
}
