package com.example.proyecto.data.local;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.local.dao.CourseDao;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.model.Course;
import com.example.proyecto.utils.AppLogger;

import java.util.ArrayList;
import java.util.List;

// SyncManager simplificado: sin red, solo opera sobre Room
public class SyncManager {
    private CourseDao courseDao;
    private MutableLiveData<Boolean> isSyncing = new MutableLiveData<>(false);
    private MutableLiveData<String> syncStatus = new MutableLiveData<>();

    public SyncManager(Context context) {
        this.courseDao = AppDatabase.getInstance(context).courseDao();
    }

    public boolean isNetworkAvailable() {
        return false; // App 100% local, sin red
    }

    public void syncCourses() {
        // No hay sincronización remota, los datos ya están en Room
        syncStatus.setValue("Datos locales");
        AppLogger.d("SyncManager", "App local, no requiere sincronización");
    }

    public List<Course> getLocalCourses() {
        List<CourseEntity> entities = courseDao.getAllCourses();
        List<Course> courses = new ArrayList<>();
        for (CourseEntity e : entities) {
            courses.add(new Course(e.id, e.name, e.description, e.category,
                    e.instructorName, e.imageUrl, e.progress));
        }
        return courses;
    }

    public void clearLocalData() {
        courseDao.deleteAllCourses();
        AppLogger.d("SyncManager", "Datos locales limpiados");
    }

    public LiveData<Boolean> getIsSyncing() { return isSyncing; }
    public LiveData<String> getSyncStatus() { return syncStatus; }
}
