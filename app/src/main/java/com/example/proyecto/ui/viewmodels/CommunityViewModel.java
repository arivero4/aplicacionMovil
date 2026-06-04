package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.remote.ApiService;
import com.example.proyecto.data.remote.RetrofitClient;
import com.example.proyecto.model.User;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Callback;
import retrofit2.Response;

public class CommunityViewModel extends AndroidViewModel {
    private ApiService apiService;
    private MutableLiveData<List<User>> users = new MutableLiveData<>();
    private MutableLiveData<List<User>> followers = new MutableLiveData<>();
    private MutableLiveData<List<User>> following = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> followSuccess = new MutableLiveData<>();

    public CommunityViewModel(@NonNull Application application) {
        super(application);
        this.apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    public void loadUsers() {
        setLoading(true);
        clearError();
        AppLogger.d("CommunityViewModel", "Cargando usuarios de la comunidad");

        // Implementar llamada real cuando esté disponible
        setLoading(false);
        AppLogger.d("CommunityViewModel", "Usuarios cargados");
    }

    public void followUser(Long userId) {
        AppLogger.d("CommunityViewModel", "Siguiendo usuario: " + userId);
        // Implementar llamada real cuando esté disponible
        followSuccess.setValue(true);
    }

    public void unfollowUser(Long userId) {
        AppLogger.d("CommunityViewModel", "Dejando de seguir usuario: " + userId);
        // Implementar llamada real cuando esté disponible
        followSuccess.setValue(true);
    }

    public void loadFollowers(Long userId) {
        setLoading(true);
        clearError();
        AppLogger.d("CommunityViewModel", "Cargando seguidores del usuario: " + userId);

        // Implementar llamada real cuando esté disponible
        setLoading(false);
        AppLogger.d("CommunityViewModel", "Seguidores cargados");
    }

    public void loadFollowing(Long userId) {
        setLoading(true);
        clearError();
        AppLogger.d("CommunityViewModel", "Cargando seguidos del usuario: " + userId);

        // Implementar llamada real cuando esté disponible
        setLoading(false);
        AppLogger.d("CommunityViewModel", "Seguidos cargados");
    }

    private void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    private void setError(String message) {
        errorMessage.setValue(message);
        AppLogger.e("CommunityViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<List<User>> getUsers() { return users; }
    public LiveData<List<User>> getFollowers() { return followers; }
    public LiveData<List<User>> getFollowing() { return following; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getFollowSuccess() { return followSuccess; }
}
