package com.example.proyecto.data.remote;

import android.content.Context;
import android.util.Log;

import com.example.proyecto.utils.SharedPrefManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    private static final String TAG = "AuthInterceptor";
    private Context context;

    public AuthInterceptor(Context context) {
        this.context = context;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        String token = SharedPrefManager.getInstance(context).getToken();
        Request originalRequest = chain.request();

        if (token == null) {
            return chain.proceed(originalRequest);
        }

        Request newRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();

        Response response = chain.proceed(newRequest);

        if (response.code() == 401) {
            Log.w(TAG, "Token expirado. Limpiando sesión");
            SharedPrefManager.getInstance(context).logout();
        }

        return response;
    }
}
