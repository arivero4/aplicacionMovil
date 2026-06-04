package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.remote.ApiService;
import com.example.proyecto.data.remote.RetrofitClient;
import com.example.proyecto.model.GradeDetail;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GradeViewModel extends AndroidViewModel {
    private ApiService apiService;
    private MutableLiveData<GradeDetail> grades = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public GradeViewModel(@NonNull Application application) {
        super(application);
        this.apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    public void loadCourseGrades(Long courseId) {
        setLoading(true);
        clearError();
        AppLogger.d("GradeViewModel", "Cargando calificaciones para curso: " + courseId);

        apiService.getCourseGrades(courseId).enqueue(new Callback<GradeDetail>() {
            @Override
            public void onResponse(Call<GradeDetail> call, Response<GradeDetail> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    grades.setValue(response.body());
                    AppLogger.d("GradeViewModel", "Calificaciones cargadas: " + response.body().getFinalGrade());
                } else {
                    setError("Error al cargar las calificaciones");
                }
            }

            @Override
            public void onFailure(Call<GradeDetail> call, Throwable t) {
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
        AppLogger.e("GradeViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<GradeDetail> getGrades() { return grades; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}
