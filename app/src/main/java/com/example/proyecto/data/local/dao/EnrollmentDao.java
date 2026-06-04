package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyecto.data.local.entities.EnrollmentEntity;

import java.util.List;

@Dao
public interface EnrollmentDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertEnrollment(EnrollmentEntity enrollment);

    @Query("SELECT * FROM enrollments WHERE courseId = :courseId AND isActive = 1")
    List<EnrollmentEntity> getEnrollmentsByCourse(long courseId);

    @Query("SELECT * FROM enrollments WHERE userId = :userId AND isActive = 1")
    List<EnrollmentEntity> getEnrollmentsByUser(long userId);

    @Query("SELECT COUNT(*) FROM enrollments WHERE courseId = :courseId AND isActive = 1")
    int countByCourse(long courseId);

    @Query("SELECT COUNT(*) FROM enrollments WHERE userId = :userId AND courseId = :courseId AND isActive = 1")
    int isEnrolled(long userId, long courseId);

    @Query("UPDATE enrollments SET isActive = 0 WHERE userId = :userId AND courseId = :courseId")
    void deleteEnrollment(long userId, long courseId);
}
