package com.example.proyecto.config;

import android.content.Context;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.SyncManager;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.PrivacyManager;
import com.example.proyecto.utils.SessionManager;
import com.example.proyecto.utils.UserPreferencesManager;

public class AppConfig {
    private static AppConfig instance;
    private Context context;
    private AppDatabase database;
    private SyncManager syncManager;
    private SessionManager sessionManager;
    private UserPreferencesManager userPreferencesManager;
    private PrivacyManager privacyManager;

    private AppConfig(Context context) {
        this.context = context;
        this.database = AppDatabase.getInstance(context);
        this.syncManager = new SyncManager(context);
        this.sessionManager = new SessionManager(context);
        this.userPreferencesManager = new UserPreferencesManager(context);
        this.privacyManager = new PrivacyManager(context);
        AppLogger.d("AppConfig", "Configuración inicializada");
    }

    public static synchronized AppConfig getInstance(Context context) {
        if (instance == null) {
            instance = new AppConfig(context.getApplicationContext());
        }
        return instance;
    }

    public AppDatabase getDatabase() {
        return database;
    }

    public SyncManager getSyncManager() {
        return syncManager;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public UserPreferencesManager getUserPreferencesManager() {
        return userPreferencesManager;
    }

    public PrivacyManager getPrivacyManager() {
        return privacyManager;
    }

    public void initializeApp() {
        AppLogger.d("AppConfig", "Inicializando aplicación");

        // Verificar sesión
        if (sessionManager.isSessionValid()) {
            AppLogger.d("AppConfig", "Sesión válida");
        }

        // Verificar GDPR
        if (!privacyManager.hasAcceptedGDPR()) {
            AppLogger.w("AppConfig", "GDPR no aceptado");
        }

        // Iniciar sincronización
        syncManager.syncCourses();

        AppLogger.d("AppConfig", "Aplicación inicializada");
    }

    public void shutdown() {
        AppLogger.d("AppConfig", "Cerrando aplicación");
        AppDatabase.closeDatabase();
        instance = null;
    }

    public String getAppVersion() {
        return "1.0.0";
    }

    public String getAppName() {
        return "Proyecto";
    }

    public int getMinimumSdkVersion() {
        return 26; // Android 8.0+
    }

    public boolean isDebugMode() {
        return true;
    }
}
