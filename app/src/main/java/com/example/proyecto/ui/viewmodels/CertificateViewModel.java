package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.remote.ApiService;
import com.example.proyecto.data.remote.RetrofitClient;
import com.example.proyecto.model.Certificate;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CertificateViewModel extends AndroidViewModel {
    private ApiService apiService;
    private MutableLiveData<Certificate> certificate = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> shareableLinkGenerated = new MutableLiveData<>();

    public CertificateViewModel(@NonNull Application application) {
        super(application);
        this.apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    public void loadCertificate(Long courseId) {
        setLoading(true);
        clearError();
        AppLogger.d("CertificateViewModel", "Cargando certificado para curso: " + courseId);

        apiService.getCertificate(courseId).enqueue(new Callback<Certificate>() {
            @Override
            public void onResponse(Call<Certificate> call, Response<Certificate> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    certificate.setValue(response.body());
                    AppLogger.d("CertificateViewModel", "Certificado cargado: " + response.body().getCertificateNumber());
                } else {
                    setError("No se encontró certificado");
                }
            }

            @Override
            public void onFailure(Call<Certificate> call, Throwable t) {
                setLoading(false);
                setError(ErrorHandler.getErrorMessage(t));
            }
        });
    }

    public void generateShareableLink(Long courseId) {
        setLoading(true);
        clearError();
        AppLogger.d("CertificateViewModel", "Generando link compartible");

        apiService.generateShareableLink(courseId).enqueue(new Callback<Certificate>() {
            @Override
            public void onResponse(Call<Certificate> call, Response<Certificate> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    certificate.setValue(response.body());
                    shareableLinkGenerated.setValue(true);
                    AppLogger.d("CertificateViewModel", "Link generado: " + response.body().getShareableLink());
                } else {
                    setError("Error al generar link");
                }
            }

            @Override
            public void onFailure(Call<Certificate> call, Throwable t) {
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
        AppLogger.e("CertificateViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<Certificate> getCertificate() { return certificate; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getShareableLinkGenerated() { return shareableLinkGenerated; }
}
