package com.example.proyecto.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.util.Date;

public class PrivacyManager {
    private static final String PREF_NAME = "privacy_preferences";
    private static final String KEY_GDPR_ACCEPTED = "gdpr_accepted";
    private static final String KEY_GDPR_ACCEPTANCE_DATE = "gdpr_acceptance_date";
    private static final String KEY_DATA_RETENTION = "data_retention_days";
    private static final String KEY_ANALYTICS_ENABLED = "analytics_enabled";
    private static final String KEY_MARKETING_ENABLED = "marketing_enabled";

    private SharedPreferences preferences;
    private Context context;

    public PrivacyManager(Context context) {
        this.context = context;
        this.preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void acceptGDPR(boolean accept) {
        preferences.edit()
                .putBoolean(KEY_GDPR_ACCEPTED, accept)
                .putLong(KEY_GDPR_ACCEPTANCE_DATE, System.currentTimeMillis())
                .apply();
        AppLogger.d("PrivacyManager", "GDPR aceptado: " + accept);
    }

    public boolean hasAcceptedGDPR() {
        return preferences.getBoolean(KEY_GDPR_ACCEPTED, false);
    }

    public void setDataRetentionDays(int days) {
        preferences.edit().putInt(KEY_DATA_RETENTION, days).apply();
    }

    public int getDataRetentionDays() {
        return preferences.getInt(KEY_DATA_RETENTION, 365); // Por defecto 1 año
    }

    public void enableAnalytics(boolean enable) {
        preferences.edit().putBoolean(KEY_ANALYTICS_ENABLED, enable).apply();
    }

    public boolean isAnalyticsEnabled() {
        return preferences.getBoolean(KEY_ANALYTICS_ENABLED, false);
    }

    public void enableMarketing(boolean enable) {
        preferences.edit().putBoolean(KEY_MARKETING_ENABLED, enable).apply();
    }

    public boolean isMarketingEnabled() {
        return preferences.getBoolean(KEY_MARKETING_ENABLED, false);
    }

    public void exportUserData(String filename) {
        // Exportar datos del usuario en formato JSON
        AppLogger.d("PrivacyManager", "Exportando datos del usuario: " + filename);
        // Implementar lógica para compilar y exportar datos
    }

    public void deleteAllUserData() {
        AppLogger.d("PrivacyManager", "Eliminando todos los datos del usuario");

        // Limpiar SharedPreferences
        preferences.edit().clear().apply();

        // Limpiar archivos de caché
        File cacheDir = context.getCacheDir();
        if (cacheDir.isDirectory()) {
            deleteDirectory(cacheDir);
        }

        // Limpiar SharedPrefManager (tokens, sesión)
        SharedPrefManager.getInstance(context).logout();

        // Limpiar base de datos local
        context.deleteDatabase("proyecto_database");

        AppLogger.d("PrivacyManager", "Datos eliminados exitosamente");
    }

    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    deleteDirectory(new File(dir, child));
                }
            }
        }
        dir.delete();
    }

    public String getPrivacyPolicyText() {
        return "Política de Privacidad:\n\n" +
                "1. Recopilamos información personal para mejorar nuestros servicios\n" +
                "2. Protegemos tus datos con cifrado de extremo a extremo\n" +
                "3. No compartimos datos con terceros sin tu consentimiento\n" +
                "4. Puedes solicitar la eliminación de tus datos en cualquier momento\n" +
                "5. Cumplimos con GDPR y regulaciones de privacidad internacionales";
    }

    public String getTermsOfServiceText() {
        return "Términos de Servicio:\n\n" +
                "1. Al usar esta aplicación, aceptas estos términos\n" +
                "2. Eres responsable de mantener la confidencialidad de tu contraseña\n" +
                "3. Nos reservamos el derecho de modificar estos términos\n" +
                "4. El uso indebido puede resultar en suspensión de cuenta\n" +
                "5. Todos los derechos de contenido son protegidos";
    }
}
