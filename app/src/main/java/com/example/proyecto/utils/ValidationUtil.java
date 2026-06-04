package com.example.proyecto.utils;

import java.util.regex.Pattern;

public class ValidationUtil {

    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$";

    private static final String PASSWORD_MIN_LENGTH = "6";
    private static final String COURSE_NAME_MIN_LENGTH = "3";
    private static final String COURSE_NAME_MAX_LENGTH = "100";

    private static final Pattern emailPattern = Pattern.compile(EMAIL_PATTERN);

    public static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty() && emailPattern.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static String getPasswordErrorMessage(String password) {
        if (password == null || password.isEmpty()) {
            return "La contraseña es requerida";
        }
        if (password.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres";
        }
        return null;
    }

    public static String getEmailErrorMessage(String email) {
        if (email == null || email.isEmpty()) {
            return "El email es requerido";
        }
        if (!isValidEmail(email)) {
            return "El email no es válido";
        }
        return null;
    }

    public static boolean isValidCourseName(String name) {
        return name != null && name.length() >= 3 && name.length() <= 100;
    }

    public static String getCourseNameErrorMessage(String name) {
        if (name == null || name.isEmpty()) {
            return "El nombre del curso es requerido";
        }
        if (name.length() < 3) {
            return "El nombre del curso debe tener al menos 3 caracteres";
        }
        if (name.length() > 100) {
            return "El nombre del curso no puede exceder 100 caracteres";
        }
        return null;
    }

    public static boolean isValidCourseDescription(String description) {
        return description != null && description.length() >= 10 && description.length() <= 1000;
    }

    public static String getCourseDescriptionErrorMessage(String description) {
        if (description == null || description.isEmpty()) {
            return "La descripción es requerida";
        }
        if (description.length() < 10) {
            return "La descripción debe tener al menos 10 caracteres";
        }
        if (description.length() > 1000) {
            return "La descripción no puede exceder 1000 caracteres";
        }
        return null;
    }

    public static boolean isValidUsername(String username) {
        return username != null && username.length() >= 3 && username.length() <= 50;
    }

    public static String getUsernameErrorMessage(String username) {
        if (username == null || username.isEmpty()) {
            return "El nombre de usuario es requerido";
        }
        if (username.length() < 3) {
            return "El nombre de usuario debe tener al menos 3 caracteres";
        }
        if (username.length() > 50) {
            return "El nombre de usuario no puede exceder 50 caracteres";
        }
        return null;
    }

    public static boolean isNetworkError(Throwable throwable) {
        if (throwable == null) return false;
        String message = throwable.getMessage();
        return message != null && (
                message.contains("Unable to resolve host") ||
                message.contains("Connection refused") ||
                message.contains("Connection timeout") ||
                message.contains("Network is unreachable")
        );
    }
}
