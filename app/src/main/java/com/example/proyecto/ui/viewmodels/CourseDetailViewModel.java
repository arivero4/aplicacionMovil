package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.dao.LessonDao;
import com.example.proyecto.data.local.dao.ModuleDao;
import com.example.proyecto.data.local.entities.LessonEntity;
import com.example.proyecto.data.local.entities.ModuleEntity;
import com.example.proyecto.model.Lesson;
import com.example.proyecto.model.Module;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class CourseDetailViewModel extends AndroidViewModel {
    private ModuleDao moduleDao;
    private LessonDao lessonDao;
    private com.example.proyecto.data.local.dao.UserProgressDao userProgressDao;
    private long currentUserId;
    private MutableLiveData<List<Module>> modules = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<int[]> courseStats = new MutableLiveData<>(); // [modules, lessons, completedLessons]

    public CourseDetailViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        this.moduleDao = db.moduleDao();
        this.lessonDao = db.lessonDao();
        this.userProgressDao = db.userProgressDao();
        this.currentUserId = com.example.proyecto.utils.SharedPrefManager
                .getInstance(application).getUserIdLong();
    }

    public void loadCourseModules(Long courseId) {
        isLoading.setValue(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            List<ModuleEntity> moduleEntities = moduleDao.getModulesByCourse(courseId);

            // IDs de lecciones completadas por este usuario
            List<Long> completedIds = currentUserId != -1
                    ? userProgressDao.getCompletedLessonIds(currentUserId)
                    : new ArrayList<>();

            List<Module> result = new ArrayList<>();
            int totalAllLessons = 0;
            boolean previousModuleCompleted = true; // El primer módulo siempre desbloqueado

            for (int mi = 0; mi < moduleEntities.size(); mi++) {
                ModuleEntity me = moduleEntities.get(mi);
                List<LessonEntity> lessonEntities = lessonDao.getLessonsByModule(me.id);
                List<Lesson> lessons = new ArrayList<>();

                int completedInModule = 0;
                for (int li = 0; li < lessonEntities.size(); li++) {
                    LessonEntity le = lessonEntities.get(li);
                    Lesson l = new Lesson(le.id, le.title, null, null, le.content);
                    boolean done = completedIds.contains(le.id);
                    l.setCompleted(done);
                    if (done) completedInModule++;

                    // Lección bloqueada si no está desbloqueado el módulo
                    // o si la lección anterior no fue completada
                    boolean moduleUnlocked = previousModuleCompleted;
                    boolean prevLessonDone = li == 0 || completedIds.contains(lessonEntities.get(li - 1).id);
                    l.setLocked(!moduleUnlocked || !prevLessonDone);

                    lessons.add(l);
                }

                totalAllLessons += lessons.size();

                Module module = new Module(me.id, me.title, lessons);
                module.setUnlocked(previousModuleCompleted);
                module.setCompletedLessons(completedInModule);
                module.setTotalLessons(lessons.size());
                // Quiz se desbloquea cuando todas las lecciones del módulo están completas
                module.setQuizUnlocked(previousModuleCompleted && completedInModule >= lessons.size());

                result.add(module);

                // El siguiente módulo se desbloquea cuando éste está completo
                previousModuleCompleted = completedInModule >= lessons.size();
            }

            int totalCompleted = completedIds.size();
            int[] stats = {moduleEntities.size(), totalAllLessons, totalCompleted};

            new Handler(Looper.getMainLooper()).post(() -> {
                isLoading.setValue(false);
                modules.setValue(result);
                courseStats.setValue(stats);
            });
        });
    }

    public LiveData<List<Module>> getModules() { return modules; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<int[]> getCourseStats() { return courseStats; }
}
