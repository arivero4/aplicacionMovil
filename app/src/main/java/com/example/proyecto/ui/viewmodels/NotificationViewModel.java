package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.remote.ApiService;
import com.example.proyecto.data.remote.RetrofitClient;
import com.example.proyecto.model.PushNotification;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationViewModel extends AndroidViewModel {
    private ApiService apiService;
    private MutableLiveData<List<PushNotification>> notifications = new MutableLiveData<>();
    private MutableLiveData<Integer> unreadCount = new MutableLiveData<>(0);
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public NotificationViewModel(@NonNull Application application) {
        super(application);
        this.apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    public void loadNotifications() {
        setLoading(true);
        clearError();
        AppLogger.d("NotificationViewModel", "Cargando notificaciones");

        // Implementar llamada real cuando esté disponible
        setLoading(false);
        AppLogger.d("NotificationViewModel", "Notificaciones cargadas");
    }

    public void markAsRead(Long notificationId) {
        AppLogger.d("NotificationViewModel", "Marcando notificación como leída: " + notificationId);
        // Implementar llamada real cuando esté disponible
    }

    public void deleteNotification(Long notificationId) {
        AppLogger.d("NotificationViewModel", "Eliminando notificación: " + notificationId);
        // Implementar llamada real cuando esté disponible
    }

    public void markAllAsRead() {
        AppLogger.d("NotificationViewModel", "Marcando todas las notificaciones como leídas");
        unreadCount.setValue(0);
        // Implementar llamada real cuando esté disponible
    }

    public void enablePushNotifications(boolean enable) {
        AppLogger.d("NotificationViewModel", "Push notifications: " + enable);
        // Implementar llamada real cuando esté disponible
    }

    private void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    private void setError(String message) {
        errorMessage.setValue(message);
        AppLogger.e("NotificationViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<List<PushNotification>> getNotifications() { return notifications; }
    public LiveData<Integer> getUnreadCount() { return unreadCount; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
}
