package com.example.proyecto.utils;

import android.content.Context;

import okhttp3.CertificatePinner;
import okhttp3.OkHttpClient;

public class SSLPinningUtil {

    public static OkHttpClient getSSLPinnedClient(Context context) {
        // Certificate pinning para mayor seguridad
        CertificatePinner certificatePinner = new CertificatePinner.Builder()
                // Reemplaza esto con tus dominios reales y certificados
                .add("proyect.edu", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                .add("api.proyect.edu", "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=")
                .build();

        return new OkHttpClient.Builder()
                .certificatePinner(certificatePinner)
                .build();
    }

    public static OkHttpClient getBasicSecureClient() {
        // Cliente OkHttp básico con configuraciones de seguridad
        return new OkHttpClient.Builder()
                .retryOnConnectionFailure(true)
                .build();
    }

    public static String getCertificatePin(String domain) {
        // Obtener el SHA-256 pin del certificado del dominio
        AppLogger.d("SSLPinning", "Obteniendo certificado pin para: " + domain);
        // Implementar lógica para obtener certificados
        return null;
    }
}
