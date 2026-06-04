package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.dao.QuizDao;
import com.example.proyecto.data.local.dao.UserDao;
import com.example.proyecto.data.local.entities.QuizResultEntity;
import com.example.proyecto.data.local.entities.UserEntity;
import com.example.proyecto.model.QuizResult;
import com.example.proyecto.utils.SharedPrefManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

public class ProfileViewModel extends AndroidViewModel {
    private UserDao userDao;
    private QuizDao quizDao;
    private SharedPrefManager prefManager;
    private MutableLiveData<Map<String, String>> userProfile = new MutableLiveData<>();
    private MutableLiveData<List<QuizResult>> quizHistory = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<int[]> stats = new MutableLiveData<>(); // [quizCount, average, lessonsCompleted]

    private com.example.proyecto.data.local.dao.UserProgressDao userProgressDao;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        this.userDao = db.userDao();
        this.quizDao = db.quizDao();
        this.userProgressDao = db.userProgressDao();
        this.prefManager = SharedPrefManager.getInstance(application);
    }

    public void loadProfileData() {
        isLoading.setValue(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            // Perfil desde BD o SharedPrefs
            Map<String, String> profile = new HashMap<>();
            UserEntity user = userDao.getActiveUser();
            if (user != null) {
                profile.put("fullName", user.username);
                profile.put("email", user.email != null ? user.email : "");
                profile.put("role", user.role != null ? user.role : "ESTUDIANTE");
            } else {
                profile.put("fullName", prefManager.getUsername() != null ? prefManager.getUsername() : "Usuario");
                profile.put("email", "");
                profile.put("role", prefManager.getRole() != null ? prefManager.getRole() : "ESTUDIANTE");
            }

            // Historial de quizzes SOLO de este usuario
            long userId = prefManager.getUserIdLong();
            List<QuizResultEntity> results = userId != -1
                    ? quizDao.getResultsByUser(userId)
                    : quizDao.getAllResults();
            List<QuizResult> history = new ArrayList<>();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            for (QuizResultEntity r : results) {
                history.add(new QuizResult(r.quizTitle, r.score, sdf.format(new Date(r.dateTaken))));
            }

            // Calcular estadísticas del usuario actual
            double avg = history.isEmpty() ? 0 : history.stream()
                    .mapToDouble(QuizResult::getScore).average().orElse(0);

            // Lecciones completadas por ESTE usuario
            int completedByUser = 0;
            if (userId != -1) {
                completedByUser = userProgressDao.getTotalCompletedLessons(userId);
            }
            int finalLessons = completedByUser;
            int[] statsData = {history.size(), (int) Math.round(avg), finalLessons};

            new Handler(Looper.getMainLooper()).post(() -> {
                isLoading.setValue(false);
                userProfile.setValue(profile);
                quizHistory.setValue(history);
                stats.setValue(statsData);
            });
        });
    }

    public LiveData<Map<String, String>> getUserProfile() { return userProfile; }
    public LiveData<List<QuizResult>> getQuizHistory() { return quizHistory; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<int[]> getStats() { return stats; }
}
