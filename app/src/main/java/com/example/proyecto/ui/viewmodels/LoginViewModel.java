package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.proyecto.data.local.entities.UserEntity;
import com.example.proyecto.data.repository.AuthRepository;
import com.example.proyecto.model.AuthResponse;

public class LoginViewModel extends AndroidViewModel {
    private AuthRepository authRepository;
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public LoginViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = new AuthRepository(application.getApplicationContext());
    }

    public LiveData<AuthResponse> login(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            errorMessage.setValue("El email es requerido");
            return new MutableLiveData<>(null);
        }
        if (password == null || password.trim().isEmpty()) {
            errorMessage.setValue("La contraseña es requerida");
            return new MutableLiveData<>(null);
        }

        isLoading.setValue(true);
        LiveData<AuthResponse> result = authRepository.login(email.trim(), password);

        // Cuando llegue el resultado, apagar el loading y mostrar error si es null
        result.observeForever(response -> {
            isLoading.setValue(false);
            if (response == null) {
                errorMessage.setValue("Email o contraseña incorrectos");
            }
        });

        return result;
    }

    public LiveData<UserEntity> checkSavedSession() {
        return authRepository.getActiveSession();
    }

    public void logout() {
        authRepository.logout();
    }

    public void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}
