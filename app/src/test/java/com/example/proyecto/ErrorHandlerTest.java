package com.example.proyecto;

import com.example.proyecto.utils.ErrorHandler;
import org.junit.Test;
import retrofit2.HttpException;
import java.io.IOException;

import static org.junit.Assert.*;

public class ErrorHandlerTest {

    @Test
    public void testGetErrorMessageWithHttpException() {
        HttpException exception401 = new HttpException(retrofit2.Response.error(401, okhttp3.ResponseBody.create(null, "")));
        String message = ErrorHandler.getErrorMessage(exception401);
        assertNotNull(message);
        assertTrue(message.contains("401") || message.contains("autenticad"));
    }

    @Test
    public void testGetErrorMessageWithIOException() {
        IOException exception = new IOException("Connection timeout");
        String message = ErrorHandler.getErrorMessage(exception);
        assertTrue(message.contains("conexión") || message.contains("Connection"));
    }

    @Test
    public void testIsAuthenticationError() {
        HttpException exception401 = new HttpException(retrofit2.Response.error(401, okhttp3.ResponseBody.create(null, "")));
        assertTrue(ErrorHandler.isAuthenticationError(exception401));

        HttpException exception400 = new HttpException(retrofit2.Response.error(400, okhttp3.ResponseBody.create(null, "")));
        assertFalse(ErrorHandler.isAuthenticationError(exception400));
    }

    @Test
    public void testIsNetworkError() {
        IOException exception = new IOException("Network error");
        assertTrue(ErrorHandler.isNetworkError(exception));

        Exception otherException = new Exception("Other error");
        assertFalse(ErrorHandler.isNetworkError(otherException));
    }

    @Test
    public void testIsServerError() {
        HttpException exception500 = new HttpException(retrofit2.Response.error(500, okhttp3.ResponseBody.create(null, "")));
        assertTrue(ErrorHandler.isServerError(exception500));

        HttpException exception400 = new HttpException(retrofit2.Response.error(400, okhttp3.ResponseBody.create(null, "")));
        assertFalse(ErrorHandler.isServerError(exception400));
    }

    @Test
    public void testIsClientError() {
        HttpException exception400 = new HttpException(retrofit2.Response.error(400, okhttp3.ResponseBody.create(null, "")));
        assertTrue(ErrorHandler.isClientError(exception400));

        HttpException exception500 = new HttpException(retrofit2.Response.error(500, okhttp3.ResponseBody.create(null, "")));
        assertFalse(ErrorHandler.isClientError(exception500));
    }
}
