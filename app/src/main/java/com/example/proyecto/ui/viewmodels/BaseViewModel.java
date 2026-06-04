package com.example.proyecto.ui.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.proyecto.utils.ErrorHandler;

public abstract class BaseViewModel extends ViewModel {
    protected MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    protected MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    public void setError(String message) {
        errorMessage.setValue(message);
    }

    public void setError(Throwable throwable) {
        errorMessage.setValue(ErrorHandler.getErrorMessage(throwable));
    }

    public void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void onAuthenticationError() {
        errorMessage.setValue("Sesión expirada. Por favor, inicia sesión nuevamente");
    }

    public void onNetworkError() {
        errorMessage.setValue("Error de conexión. Verifica tu conexión a internet");
    }

    public void onServerError() {
        errorMessage.setValue("Error del servidor. Intenta más tarde");
    }
}
