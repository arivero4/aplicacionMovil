package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.remote.ApiService;
import com.example.proyecto.data.remote.RetrofitClient;
import com.example.proyecto.model.CourseRecommendation;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecommendationViewModel extends AndroidViewModel {
    private ApiService apiService;
    private MutableLiveData<List<CourseRecommendation>> recommendations = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public RecommendationViewModel(@NonNull Application application) {
        super(application);
        this.apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    public void loadRecommendations() {
        setLoading(true);
        clearError();
        AppLogger.d("RecommendationViewModel", "Cargando recomendaciones");

        apiService.getRecommendedCourses().enqueue(new Callback<List<CourseRecommendation>>() {
            @Override
            public void onResponse(Call<List<CourseRecommendation>> call, Response<List<CourseRecommendation>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    recommendations.setValue(response.body());
                    AppLogger.d("RecommendationViewModel", "Recomendaciones cargadas: " + response.body().size());
                } else {
                    setError("Error al cargar recomendaciones");
                }
            }

            @Override
            public void onFailure(Call<List<CourseRecommendation>> call, Throwable t) {
                setLoading(false);
                setError(ErrorHandler.getErrorMessage(t));
            }
        });
    }

    private void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    private void setError(String message) {
        errorMessage.setValue(message);
        AppLogger.e("RecommendationViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<List<CourseRecommendation>> getRecommendations() { return recommendations; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}
