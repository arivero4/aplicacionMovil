package com.example.proyecto.utils;

import android.util.Log;

public class AppLogger {
    private static final String DEFAULT_TAG = "ProyectoApp";
    private static final boolean DEBUG = true;

    public static void d(String message) {
        if (DEBUG) {
            Log.d(DEFAULT_TAG, message);
        }
    }

    public static void d(String tag, String message) {
        if (DEBUG) {
            Log.d(tag, message);
        }
    }

    public static void e(String message) {
        Log.e(DEFAULT_TAG, message);
    }

    public static void e(String tag, String message) {
        Log.e(tag, message);
    }

    public static void e(String tag, String message, Throwable throwable) {
        Log.e(tag, message, throwable);
    }

    public static void w(String message) {
        Log.w(DEFAULT_TAG, message);
    }

    public static void w(String tag, String message) {
        Log.w(tag, message);
    }

    public static void i(String message) {
        Log.i(DEFAULT_TAG, message);
    }

    public static void i(String tag, String message) {
        Log.i(tag, message);
    }

    public static void logApiCall(String method, String url) {
        d("API_CALL", "→ " + method + " " + url);
    }

    public static void logApiResponse(String url, int statusCode) {
        d("API_RESPONSE", "← " + url + " [" + statusCode + "]");
    }

    public static void logApiError(String url, String error) {
        e("API_ERROR", "✗ " + url + " - " + error);
    }

    public static void logViewModelEvent(String viewModel, String event) {
        d("VIEW_MODEL", viewModel + ": " + event);
    }
}
