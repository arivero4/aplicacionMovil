package com.example.proyecto.utils;

import retrofit2.HttpException;
import java.io.IOException;

public class ErrorHandler {

    public static String getErrorMessage(Throwable throwable) {
        if (throwable == null) {
            return "Error desconocido";
        }

        if (throwable instanceof HttpException) {
            HttpException httpException = (HttpException) throwable;
            switch (httpException.code()) {
                case 400:
                    return "Solicitud inválida";
                case 401:
                    return "No autenticado. Por favor, inicia sesión nuevamente";
                case 403:
                    return "No tienes permiso para esta acción";
                case 404:
                    return "Recurso no encontrado";
                case 409:
                    return "Conflicto: Este recurso ya existe";
                case 500:
                    return "Error del servidor. Intenta más tarde";
                case 503:
                    return "Servicio no disponible. Intenta más tarde";
                default:
                    return "Error HTTP " + httpException.code();
            }
        }

        if (throwable instanceof IOException) {
            return "Error de conexión. Verifica tu conexión a internet";
        }

        String message = throwable.getMessage();
        if (message != null && !message.isEmpty()) {
            return message;
        }

        return "Error desconocido. Intenta nuevamente";
    }

    public static boolean isAuthenticationError(Throwable throwable) {
        if (throwable instanceof HttpException) {
            return ((HttpException) throwable).code() == 401;
        }
        return false;
    }

    public static boolean isNetworkError(Throwable throwable) {
        return throwable instanceof IOException;
    }

    public static boolean isServerError(Throwable throwable) {
        if (throwable instanceof HttpException) {
            int code = ((HttpException) throwable).code();
            return code >= 500 && code < 600;
        }
        return false;
    }

    public static boolean isClientError(Throwable throwable) {
        if (throwable instanceof HttpException) {
            int code = ((HttpException) throwable).code();
            return code >= 400 && code < 500;
        }
        return false;
    }
}
