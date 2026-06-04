package com.example.proyecto.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.proyecto.data.local.dao.AnnouncementDao;
import com.example.proyecto.data.local.dao.CourseDao;
import com.example.proyecto.data.local.dao.EnrollmentDao;
import com.example.proyecto.data.local.dao.LessonDao;
import com.example.proyecto.data.local.dao.ModuleDao;
import com.example.proyecto.data.local.dao.PracticeExerciseDao;
import com.example.proyecto.data.local.dao.QuizDao;
import com.example.proyecto.data.local.dao.SyncStatusDao;
import com.example.proyecto.data.local.dao.UserDao;
import com.example.proyecto.data.local.dao.UserProgressDao;
import com.example.proyecto.data.local.entities.AnnouncementEntity;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.data.local.entities.EnrollmentEntity;
import com.example.proyecto.data.local.entities.LessonEntity;
import com.example.proyecto.data.local.entities.ModuleEntity;
import com.example.proyecto.data.local.entities.OptionEntity;
import com.example.proyecto.data.local.entities.PracticeExercise;
import com.example.proyecto.data.local.entities.QuestionEntity;
import com.example.proyecto.data.local.entities.QuizEntity;
import com.example.proyecto.data.local.entities.QuizResultEntity;
import com.example.proyecto.data.local.entities.SyncStatus;
import com.example.proyecto.data.local.entities.UserEntity;
import com.example.proyecto.data.local.entities.UserLessonProgress;

import java.util.concurrent.Executors;

@Database(entities = {
        UserEntity.class,
        CourseEntity.class,
        ModuleEntity.class,
        LessonEntity.class,
        QuizEntity.class,
        QuestionEntity.class,
        OptionEntity.class,
        QuizResultEntity.class,
        UserLessonProgress.class,
        PracticeExercise.class,
        SyncStatus.class,
        EnrollmentEntity.class,
        AnnouncementEntity.class
}, version = 10, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;
    private static final String DATABASE_NAME = "proyecto_database";

    public abstract UserDao userDao();
    public abstract CourseDao courseDao();
    public abstract ModuleDao moduleDao();
    public abstract LessonDao lessonDao();
    public abstract QuizDao quizDao();
    public abstract UserProgressDao userProgressDao();
    public abstract PracticeExerciseDao practiceExerciseDao();
    public abstract SyncStatusDao syncStatusDao();
    public abstract EnrollmentDao enrollmentDao();
    public abstract AnnouncementDao announcementDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    DATABASE_NAME
            )
            .fallbackToDestructiveMigration()
            .addCallback(new RoomDatabase.Callback() {
                @Override
                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                    super.onCreate(db);
                    Executors.newSingleThreadExecutor().execute(() ->
                            DatabaseSeeder.seed(getInstance(context))
                    );
                }
                @Override
                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                    super.onOpen(db);
                    // También verifica al abrir: complementa ejercicios si faltan
                    Executors.newSingleThreadExecutor().execute(() ->
                            DatabaseSeeder.seed(getInstance(context))
                    );
                }
            })
            .build();
        }
        return instance;
    }

    public static void closeDatabase() {
        if (instance != null && instance.isOpen()) {
            instance.close();
            instance = null;
        }
    }
}
