package com.example.proyecto.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.dao.UserDao;
import com.example.proyecto.data.local.entities.UserEntity;
import com.example.proyecto.model.AuthResponse;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.PasswordUtil;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuthRepository {
    private static final String TAG = "AuthRepository";
    private UserDao userDao;
    private SharedPrefManager prefManager;
    private ExecutorService executor;
    private Handler mainHandler;

    public AuthRepository(Context context) {
        this.userDao = AppDatabase.getInstance(context).userDao();
        this.prefManager = SharedPrefManager.getInstance(context);
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // LOGIN: valida email + contraseña contra la BD local
    public LiveData<AuthResponse> login(String email, String password) {
        MutableLiveData<AuthResponse> result = new MutableLiveData<>();
        executor.execute(() -> {
            String hash = PasswordUtil.hash(password);
            UserEntity user = userDao.validateCredentials(email, hash);
            if (user != null) {
                // Marcar sesión activa
                userDao.deactivateAllUsers();
                userDao.setActiveUser(user.id, System.currentTimeMillis());
                // Guardar en SharedPrefs para acceso rápido
                prefManager.saveUser(String.valueOf(user.id), user.username, user.role);
                AppLogger.d(TAG, "Login exitoso: " + user.username);
                AuthResponse auth = new AuthResponse(String.valueOf(user.id), user.username, user.role);
                mainHandler.post(() -> result.setValue(auth));
            } else {
                AppLogger.w(TAG, "Credenciales incorrectas para: " + email);
                mainHandler.post(() -> result.setValue(null));
            }
        });
        return result;
    }

    // REGISTRO: crea un nuevo usuario en la BD local
    public LiveData<RegisterResult> register(String username, String email, String password, String role) {
        MutableLiveData<RegisterResult> result = new MutableLiveData<>();
        executor.execute(() -> {
            // Verificar si el email ya existe
            int count = userDao.countByEmail(email);
            if (count > 0) {
                AppLogger.w(TAG, "Email ya registrado: " + email);
                mainHandler.post(() -> result.setValue(RegisterResult.emailExists()));
                return;
            }
            // Crear usuario con contraseña hasheada
            String hash = PasswordUtil.hash(password);
            UserEntity newUser = new UserEntity(username, email, hash, role);
            try {
                userDao.insertUser(newUser);
                AppLogger.d(TAG, "Usuario registrado: " + username);
                mainHandler.post(() -> result.setValue(RegisterResult.success()));
            } catch (Exception e) {
                AppLogger.e(TAG, "Error al registrar: " + e.getMessage());
                mainHandler.post(() -> result.setValue(RegisterResult.error("Error al crear usuario")));
            }
        });
        return result;
    }

    // LOGOUT: desactiva sesión en BD y limpia SharedPrefs
    public void logout() {
        executor.execute(() -> {
            userDao.deactivateAllUsers();
            prefManager.logout();
            AppLogger.d(TAG, "Sesión cerrada");
        });
    }

    // Restaurar sesión activa al abrir la app
    public LiveData<UserEntity> getActiveSession() {
        MutableLiveData<UserEntity> sessionData = new MutableLiveData<>();
        executor.execute(() -> {
            UserEntity user = userDao.getActiveUser();
            mainHandler.post(() -> sessionData.setValue(user));
        });
        return sessionData;
    }

    // Clase interna para resultados del registro
    public static class RegisterResult {
        public enum Status { SUCCESS, EMAIL_EXISTS, ERROR }
        public final Status status;
        public final String errorMessage;

        private RegisterResult(Status status, String errorMessage) {
            this.status = status;
            this.errorMessage = errorMessage;
        }

        public static RegisterResult success() {
            return new RegisterResult(Status.SUCCESS, null);
        }

        public static RegisterResult emailExists() {
            return new RegisterResult(Status.EMAIL_EXISTS, "El email ya está registrado");
        }

        public static RegisterResult error(String msg) {
            return new RegisterResult(Status.ERROR, msg);
        }

        public boolean isSuccess() { return status == Status.SUCCESS; }
    }
}
