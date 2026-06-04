package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.repository.AuthRepository;
import com.example.proyecto.model.RegisterRequest;

public class RegisterViewModel extends AndroidViewModel {
    private AuthRepository authRepository;
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<Boolean> registerSuccess = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public RegisterViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = new AuthRepository(application.getApplicationContext());
    }

    public void register(RegisterRequest request) {
        if (request == null || request.getUsername() == null || request.getEmail() == null) {
            errorMessage.setValue("Datos de registro inválidos");
            return;
        }

        isLoading.setValue(true);
        errorMessage.setValue(null);

        authRepository.register(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getRole()
        ).observeForever(result -> {
            isLoading.setValue(false);
            if (result == null) return;
            if (result.isSuccess()) {
                registerSuccess.setValue(true);
            } else {
                errorMessage.setValue(result.errorMessage);
            }
        });
    }

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getRegisterSuccess() { return registerSuccess; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}
