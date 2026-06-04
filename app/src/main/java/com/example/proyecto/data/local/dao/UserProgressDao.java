package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyecto.data.local.entities.UserLessonProgress;

import java.util.List;

@Dao
public interface UserProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void markLessonCompleted(UserLessonProgress progress);

    @Query("SELECT * FROM user_lesson_progress WHERE userId = :userId")
    List<UserLessonProgress> getProgressForUser(long userId);

    @Query("SELECT COUNT(*) FROM user_lesson_progress WHERE userId = :userId AND isCompleted = 1")
    int getTotalCompletedLessons(long userId);

    @Query("SELECT COUNT(*) FROM user_lesson_progress " +
           "WHERE userId = :userId AND isCompleted = 1 " +
           "AND lessonId IN (SELECT id FROM lessons WHERE moduleId IN " +
           "(SELECT id FROM modules WHERE courseId = :courseId))")
    int getCompletedLessonsByCourse(long userId, long courseId);

    @Query("SELECT COUNT(*) FROM lessons WHERE moduleId IN " +
           "(SELECT id FROM modules WHERE courseId = :courseId)")
    int getTotalLessonsByCourse(long courseId);

    @Query("SELECT lessonId FROM user_lesson_progress WHERE userId = :userId AND isCompleted = 1")
    List<Long> getCompletedLessonIds(long userId);

    @Query("SELECT COUNT(*) FROM user_lesson_progress WHERE userId = :userId AND lessonId = :lessonId AND isCompleted = 1")
    int isLessonCompleted(long userId, long lessonId);
}
