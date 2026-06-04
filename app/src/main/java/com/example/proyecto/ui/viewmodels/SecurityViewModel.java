package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.utils.BiometricManager;
import com.example.proyecto.utils.EncryptionUtil;
import com.example.proyecto.utils.PrivacyManager;
import com.example.proyecto.utils.AppLogger;

public class SecurityViewModel extends AndroidViewModel {
    private BiometricManager biometricManager;
    private PrivacyManager privacyManager;
    private MutableLiveData<Boolean> isBiometricAvailable = new MutableLiveData<>(false);
    private MutableLiveData<Boolean> gdprAccepted = new MutableLiveData<>();
    private MutableLiveData<String> securityStatus = new MutableLiveData<>();

    public SecurityViewModel(@NonNull Application application) {
        super(application);
        this.biometricManager = new BiometricManager(application);
        this.privacyManager = new PrivacyManager(application);

        gdprAccepted.setValue(privacyManager.hasAcceptedGDPR());
        AppLogger.d("SecurityViewModel", "Inicializado");
    }

    public void acceptGDPR(boolean accept) {
        privacyManager.acceptGDPR(accept);
        gdprAccepted.setValue(accept);
        if (accept) {
            securityStatus.setValue("Políticas de privacidad aceptadas");
        }
        AppLogger.d("SecurityViewModel", "GDPR: " + accept);
    }

    public void enableBiometric(boolean enable) {
        if (enable) {
            securityStatus.setValue("Autenticación biométrica habilitada");
        } else {
            securityStatus.setValue("Autenticación biométrica deshabilitada");
        }
        AppLogger.d("SecurityViewModel", "Biometría: " + enable);
    }

    public void enableAnalytics(boolean enable) {
        privacyManager.enableAnalytics(enable);
        AppLogger.d("SecurityViewModel", "Analytics: " + enable);
    }

    public void enableMarketing(boolean enable) {
        privacyManager.enableMarketing(enable);
        AppLogger.d("SecurityViewModel", "Marketing: " + enable);
    }

    public void exportUserData() {
        AppLogger.d("SecurityViewModel", "Exportando datos del usuario");
        privacyManager.exportUserData("user_data_export.json");
        securityStatus.setValue("Exportación iniciada");
    }

    public void deleteAllUserData() {
        AppLogger.d("SecurityViewModel", "Solicitando eliminación de datos");
        privacyManager.deleteAllUserData();
        securityStatus.setValue("Todos los datos han sido eliminados");
    }

    public String getPrivacyPolicy() {
        return privacyManager.getPrivacyPolicyText();
    }

    public String getTermsOfService() {
        return privacyManager.getTermsOfServiceText();
    }

    public MutableLiveData<Boolean> getIsBiometricAvailable() {
        return isBiometricAvailable;
    }

    public MutableLiveData<Boolean> getGdprAccepted() {
        return gdprAccepted;
    }

    public MutableLiveData<String> getSecurityStatus() {
        return securityStatus;
    }

    public BiometricManager getBiometricManager() {
        return biometricManager;
    }

    public PrivacyManager getPrivacyManager() {
        return privacyManager;
    }
}
