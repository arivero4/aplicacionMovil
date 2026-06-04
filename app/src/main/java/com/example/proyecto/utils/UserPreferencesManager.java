package com.example.proyecto.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class UserPreferencesManager {
    private static final String PREF_NAME = "user_preferences";
    private static final String KEY_THEME = "theme";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_LAST_SEARCH_QUERY = "last_search_query";
    private static final String KEY_FILTER_CATEGORY = "filter_category";
    private static final String KEY_FILTER_DIFFICULTY = "filter_difficulty";

    private SharedPreferences preferences;

    public UserPreferencesManager(Context context) {
        this.preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setTheme(String theme) {
        preferences.edit().putString(KEY_THEME, theme).apply();
    }

    public String getTheme() {
        return preferences.getString(KEY_THEME, "light");
    }

    public void setNotificationsEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public boolean areNotificationsEnabled() {
        return preferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setDarkMode(boolean darkMode) {
        preferences.edit().putBoolean(KEY_DARK_MODE, darkMode).apply();
    }

    public boolean isDarkModeEnabled() {
        return preferences.getBoolean(KEY_DARK_MODE, false);
    }

    public void setLastSearchQuery(String query) {
        preferences.edit().putString(KEY_LAST_SEARCH_QUERY, query).apply();
    }

    public String getLastSearchQuery() {
        return preferences.getString(KEY_LAST_SEARCH_QUERY, "");
    }

    public void setFilterCategory(String category) {
        preferences.edit().putString(KEY_FILTER_CATEGORY, category).apply();
    }

    public String getFilterCategory() {
        return preferences.getString(KEY_FILTER_CATEGORY, "");
    }

    public void setFilterDifficulty(String difficulty) {
        preferences.edit().putString(KEY_FILTER_DIFFICULTY, difficulty).apply();
    }

    public String getFilterDifficulty() {
        return preferences.getString(KEY_FILTER_DIFFICULTY, "");
    }

    public void clearAllPreferences() {
        preferences.edit().clear().apply();
    }
}
