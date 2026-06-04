package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyecto.data.local.entities.OptionEntity;
import com.example.proyecto.data.local.entities.QuestionEntity;
import com.example.proyecto.data.local.entities.QuizEntity;
import com.example.proyecto.data.local.entities.QuizResultEntity;

import java.util.List;

@Dao
public interface QuizDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertQuiz(QuizEntity quiz);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertQuestion(QuestionEntity question);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertOption(OptionEntity option);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertQuizResult(QuizResultEntity result);

    @Query("SELECT * FROM quizzes WHERE moduleId = :moduleId LIMIT 1")
    QuizEntity getQuizByModule(long moduleId);

    @Query("SELECT * FROM questions WHERE quizId = :quizId ORDER BY orderNumber ASC")
    List<QuestionEntity> getQuestionsByQuiz(long quizId);

    @Query("SELECT * FROM options WHERE questionId = :questionId")
    List<OptionEntity> getOptionsByQuestion(long questionId);

    @Query("SELECT * FROM quiz_results ORDER BY dateTaken DESC")
    List<QuizResultEntity> getAllResults();

    @Query("SELECT * FROM quiz_results WHERE userId = :userId ORDER BY dateTaken DESC")
    List<QuizResultEntity> getResultsByUser(long userId);

    @Query("SELECT COUNT(*) FROM quizzes")
    int getQuizCount();
}
