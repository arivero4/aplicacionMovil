package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.local.SyncManager;
import com.example.proyecto.model.Course;
import com.example.proyecto.utils.AppLogger;

import java.util.List;

public class OfflineViewModel extends AndroidViewModel {
    private SyncManager syncManager;
    private MutableLiveData<List<Course>> offlineCourses = new MutableLiveData<>();
    private MutableLiveData<Boolean> isOfflineMode = new MutableLiveData<>(false);
    private LiveData<Boolean> isSyncing;
    private LiveData<String> syncStatus;

    public OfflineViewModel(@NonNull Application application) {
        super(application);
        this.syncManager = new SyncManager(application);
        this.isSyncing = syncManager.getIsSyncing();
        this.syncStatus = syncManager.getSyncStatus();
    }

    public void checkNetworkAndSync() {
        boolean hasNetwork = syncManager.isNetworkAvailable();
        isOfflineMode.setValue(!hasNetwork);
        AppLogger.d("OfflineViewModel", "Red disponible: " + hasNetwork);

        if (hasNetwork) {
            syncManager.syncCourses();
        } else {
            loadOfflineCourses();
        }
    }

    public void loadOfflineCourses() {
        AppLogger.d("OfflineViewModel", "Cargando cursos offline");
        List<Course> courses = syncManager.getLocalCourses();
        offlineCourses.setValue(courses);
        isOfflineMode.setValue(true);
    }

    public void forceSyncCourses() {
        AppLogger.d("OfflineViewModel", "Forzando sincronización");
        if (syncManager.isNetworkAvailable()) {
            syncManager.syncCourses();
            isOfflineMode.setValue(false);
        } else {
            AppLogger.w("OfflineViewModel", "No hay conexión para sincronizar");
        }
    }

    public void clearOfflineData() {
        AppLogger.d("OfflineViewModel", "Limpiando datos offline");
        syncManager.clearLocalData();
        offlineCourses.setValue(null);
    }

    public LiveData<List<Course>> getOfflineCourses() {
        return offlineCourses;
    }

    public LiveData<Boolean> getIsOfflineMode() {
        return isOfflineMode;
    }

    public LiveData<Boolean> getIsSyncing() {
        return isSyncing;
    }

    public LiveData<String> getSyncStatus() {
        return syncStatus;
    }

    public boolean isNetworkAvailable() {
        return syncManager.isNetworkAvailable();
    }
}
