package com.example.proyecto.utils;

import android.content.Context;

import androidx.biometric.BiometricPrompt;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.MutableLiveData;

import java.util.concurrent.Executors;

public class BiometricManager {
    private Context context;
    private MutableLiveData<Boolean> isAuthenticated = new MutableLiveData<>(false);
    private MutableLiveData<String> authError = new MutableLiveData<>();

    public BiometricManager(Context context) {
        this.context = context;
    }

    public void authenticate(FragmentActivity activity, BiometricCallback callback) {
        if (!isBiometricAvailable(activity)) {
            authError.setValue("Autenticación biométrica no disponible");
            callback.onError("Autenticación biométrica no disponible");
            return;
        }

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Autenticación")
                .setSubtitle("Usa tu huella digital o rostro para continuar")
                .setNegativeButtonText("Cancelar")
                .build();

        BiometricPrompt biometricPrompt = new BiometricPrompt(
                activity,
                Executors.newSingleThreadExecutor(),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        isAuthenticated.setValue(true);
                        AppLogger.d("BiometricManager", "Autenticación biométrica exitosa");
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        authError.setValue(errString.toString());
                        AppLogger.e("BiometricManager", "Error biométrico: " + errString);
                        callback.onError(errString.toString());
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        authError.setValue("Autenticación fallida");
                        AppLogger.w("BiometricManager", "Autenticación biométrica fallida");
                        callback.onFailed();
                    }
                });

        biometricPrompt.authenticate(promptInfo);
    }

    public boolean isBiometricAvailable(FragmentActivity activity) {
        androidx.biometric.BiometricManager manager =
                androidx.biometric.BiometricManager.from(activity);
        int canAuthenticate = manager.canAuthenticate(
                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG |
                androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
        );
        return canAuthenticate == androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS;
    }

    public MutableLiveData<Boolean> getIsAuthenticated() {
        return isAuthenticated;
    }

    public MutableLiveData<String> getAuthError() {
        return authError;
    }

    public interface BiometricCallback {
        void onSuccess();
        void onError(String error);
        void onFailed();
    }
}
