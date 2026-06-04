package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyecto.data.local.entities.PracticeExercise;

import java.util.List;

@Dao
public interface PracticeExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertExercise(PracticeExercise exercise);

    @Query("SELECT * FROM practice_exercises WHERE lessonId = :lessonId ORDER BY orderNumber ASC")
    List<PracticeExercise> getExercisesByLesson(long lessonId);

    @Query("SELECT COUNT(*) FROM practice_exercises")
    int getExerciseCount();
}
