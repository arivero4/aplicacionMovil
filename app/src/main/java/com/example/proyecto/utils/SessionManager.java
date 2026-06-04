package com.example.proyecto.utils;

import android.content.Context;

public class SessionManager {
    private SharedPrefManager prefManager;

    public SessionManager(Context context) {
        this.prefManager = SharedPrefManager.getInstance(context);
    }

    public boolean isSessionValid() {
        String token = prefManager.getToken();
        String username = prefManager.getUsername();
        return token != null && !token.isEmpty() && username != null && !username.isEmpty();
    }

    public void clearSession() {
        prefManager.logout();
    }

    public String getToken() {
        return prefManager.getToken();
    }

    public String getUsername() {
        return prefManager.getUsername();
    }

    public String getRole() {
        return prefManager.getRole();
    }

    public boolean isInstructor() {
        String role = getRole();
        return role != null && role.equals("INSTRUCTOR");
    }

    public boolean isAdmin() {
        String role = getRole();
        return role != null && role.equals("ADMIN");
    }

    public boolean isStudent() {
        String role = getRole();
        return role != null && role.equals("STUDENT");
    }

    public boolean hasPermission(String permission) {
        String role = getRole();
        if (role == null) return false;

        switch (permission) {
            case "CREATE_COURSE":
                return isInstructor() || isAdmin();
            case "EDIT_COURSE":
                return isInstructor() || isAdmin();
            case "DELETE_COURSE":
                return isAdmin();
            case "VIEW_ANALYTICS":
                return isInstructor() || isAdmin();
            default:
                return false;
        }
    }
}
