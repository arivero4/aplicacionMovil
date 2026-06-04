package com.example.proyecto.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static final String PREF_SESSION = "edu_platform_session";
    private static final String PREF_REMEMBER = "edu_platform_remember";

    // Claves de sesión activa
    private static final String KEY_TOKEN     = "key_token";
    private static final String KEY_USER_ID   = "key_user_id";
    private static final String KEY_USERNAME  = "key_username";
    private static final String KEY_ROLE      = "key_role";

    // Claves para "recordar email"
    private static final String KEY_SAVED_EMAIL   = "key_saved_email";
    private static final String KEY_REMEMBER_ME   = "key_remember_me";

    private static SharedPrefManager mInstance;
    private final SharedPreferences session;
    private final SharedPreferences remember;

    private SharedPrefManager(Context context) {
        session  = context.getApplicationContext().getSharedPreferences(PREF_SESSION,  Context.MODE_PRIVATE);
        remember = context.getApplicationContext().getSharedPreferences(PREF_REMEMBER, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new SharedPrefManager(context);
        }
        return mInstance;
    }

    // ── Sesión activa ──────────────────────────────────────────────────

    public void saveUser(String userId, String username, String role) {
        session.edit()
                .putString(KEY_TOKEN,    userId)
                .putString(KEY_USER_ID,  userId)
                .putString(KEY_USERNAME, username)
                .putString(KEY_ROLE,     role)
                .apply();
    }

    public boolean isLoggedIn() {
        return session.getString(KEY_TOKEN, null) != null;
    }

    public String getToken()    { return session.getString(KEY_TOKEN,    null); }
    public String getUserId()   { return session.getString(KEY_USER_ID,  null); }
    public String getUsername() { return session.getString(KEY_USERNAME, null); }
    public String getRole()     { return session.getString(KEY_ROLE,     null); }

    public long getUserIdLong() {
        String id = getUserId();
        if (id == null) return -1L;
        try { return Long.parseLong(id); } catch (Exception e) { return -1L; }
    }

    /** Cierra sesión activa pero conserva el email recordado */
    public void logout() {
        session.edit().clear().apply();
    }

    // ── Recordar email ────────────────────────────────────────────────

    public void saveRememberEmail(String email) {
        remember.edit()
                .putString(KEY_SAVED_EMAIL, email)
                .putBoolean(KEY_REMEMBER_ME, true)
                .apply();
    }

    public void clearRememberEmail() {
        remember.edit()
                .remove(KEY_SAVED_EMAIL)
                .putBoolean(KEY_REMEMBER_ME, false)
                .apply();
    }

    public String getSavedEmail() {
        return remember.getString(KEY_SAVED_EMAIL, "");
    }

    public boolean isRememberMeEnabled() {
        return remember.getBoolean(KEY_REMEMBER_ME, false);
    }
}
