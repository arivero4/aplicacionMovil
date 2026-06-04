package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.proyecto.data.local.entities.CourseEntity;

import java.util.List;

@Dao
public interface CourseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertCourse(CourseEntity course);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCourses(List<CourseEntity> courses);

    @Update
    void updateCourse(CourseEntity course);

    @Delete
    void deleteCourse(CourseEntity course);

    @Query("SELECT * FROM courses ORDER BY name ASC")
    List<CourseEntity> getAllCourses();

    @Query("SELECT * FROM courses WHERE id = :courseId LIMIT 1")
    CourseEntity getCourseById(long courseId);

    @Query("SELECT * FROM courses WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    List<CourseEntity> searchCourses(String query);

    @Query("SELECT * FROM courses WHERE category = :category ORDER BY name ASC")
    List<CourseEntity> getCoursesByCategory(String category);

    @Query("SELECT * FROM courses WHERE difficulty = :difficulty ORDER BY name ASC")
    List<CourseEntity> getCoursesByDifficulty(String difficulty);

    @Query("DELETE FROM courses WHERE id = :courseId")
    void deleteCourseById(long courseId);

    @Query("DELETE FROM courses")
    void deleteAllCourses();

    @Query("SELECT COUNT(*) FROM courses")
    int getCourseCount();

    @Query("SELECT DISTINCT category FROM courses WHERE category IS NOT NULL")
    List<String> getAllCategories();

    @Query("UPDATE courses SET isFavorite = :fav WHERE id = :courseId")
    void setFavorite(long courseId, boolean fav);

    @Query("SELECT * FROM courses WHERE isFavorite = 1 ORDER BY name ASC")
    List<CourseEntity> getFavoriteCourses();

    @Query("UPDATE courses SET completedLessons = :completed, totalLessons = :total, progress = :progress WHERE id = :courseId")
    void updateProgress(long courseId, int completed, int total, int progress);

    // Cursos propios del instructor + cursos del seeder (instructorId=0 = sin asignar)
    @Query("SELECT * FROM courses WHERE instructorId = :instructorId OR instructorId = 0 ORDER BY name ASC")
    List<CourseEntity> getCoursesByInstructor(long instructorId);

    // Asignar cursos sin dueño al instructor actual
    @Query("UPDATE courses SET instructorId = :instructorId WHERE instructorId = 0")
    void claimUnownedCourses(long instructorId);

    @Query("UPDATE courses SET isPublished = :isPublished WHERE id = :courseId")
    void togglePublished(long courseId, boolean isPublished);

    @Query("UPDATE courses SET enrollmentCount = :count WHERE id = :courseId")
    void updateEnrollmentCount(long courseId, int count);

    @Query("SELECT * FROM courses WHERE isPublished = 1 ORDER BY name ASC")
    List<CourseEntity> getPublishedCourses();
}
