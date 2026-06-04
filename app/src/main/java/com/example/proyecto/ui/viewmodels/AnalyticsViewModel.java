package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.remote.ApiService;
import com.example.proyecto.data.remote.RetrofitClient;
import com.example.proyecto.model.UserAnalytics;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyticsViewModel extends AndroidViewModel {
    private ApiService apiService;
    private MutableLiveData<UserAnalytics> analytics = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public AnalyticsViewModel(@NonNull Application application) {
        super(application);
        this.apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    public void loadUserAnalytics() {
        setLoading(true);
        clearError();
        AppLogger.d("AnalyticsViewModel", "Cargando analíticas del usuario");

        // Nota: Esta es una llamada simulada. Necesitas actualizar ApiService
        // con el endpoint real para obtener analytics
        setLoading(false);

        // Para demostración, crear datos de ejemplo
        UserAnalytics analyticsData = new UserAnalytics();
        analyticsData.setTotalCoursesEnrolled(5);
        analyticsData.setTotalCoursesCompleted(3);
        analyticsData.setTotalLessonsCompleted(45);
        analyticsData.setAverageQuizScore(87.5);
        analyticsData.setTotalLearningTimeMinutes(3600);
        analyticsData.setCurrentStreak(15);
        analyticsData.setLongestStreak(30);
        analyticsData.setOverallProgress(76.0);

        analytics.setValue(analyticsData);
        AppLogger.d("AnalyticsViewModel", "Analíticas cargadas");
    }

    private void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    private void setError(String message) {
        errorMessage.setValue(message);
        AppLogger.e("AnalyticsViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<UserAnalytics> getAnalytics() { return analytics; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}
