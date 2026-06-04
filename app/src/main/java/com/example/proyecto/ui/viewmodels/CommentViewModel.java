package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.remote.ApiService;
import com.example.proyecto.data.remote.RetrofitClient;
import com.example.proyecto.model.Comment;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CommentViewModel extends AndroidViewModel {
    private ApiService apiService;
    private MutableLiveData<List<Comment>> comments = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> commentAdded = new MutableLiveData<>();

    public CommentViewModel(@NonNull Application application) {
        super(application);
        this.apiService = RetrofitClient.getApiService(application.getApplicationContext());
    }

    public void loadComments(Long lessonId) {
        setLoading(true);
        clearError();
        AppLogger.d("CommentViewModel", "Cargando comentarios para lección: " + lessonId);

        apiService.getComments(lessonId).enqueue(new Callback<List<Comment>>() {
            @Override
            public void onResponse(Call<List<Comment>> call, Response<List<Comment>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    comments.setValue(response.body());
                    AppLogger.d("CommentViewModel", "Comentarios cargados: " + response.body().size());
                } else {
                    setError("Error al cargar comentarios");
                }
            }

            @Override
            public void onFailure(Call<List<Comment>> call, Throwable t) {
                setLoading(false);
                setError(ErrorHandler.getErrorMessage(t));
            }
        });
    }

    public void addComment(Long lessonId, String content) {
        if (content == null || content.trim().isEmpty()) {
            setError("El comentario no puede estar vacío");
            return;
        }

        setLoading(true);
        clearError();

        Comment comment = new Comment();
        comment.setContent(content);

        apiService.addComment(lessonId, comment).enqueue(new Callback<Comment>() {
            @Override
            public void onResponse(Call<Comment> call, Response<Comment> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    commentAdded.setValue(true);
                    loadComments(lessonId);
                    AppLogger.d("CommentViewModel", "Comentario agregado exitosamente");
                } else {
                    setError("Error al agregar comentario");
                }
            }

            @Override
            public void onFailure(Call<Comment> call, Throwable t) {
                setLoading(false);
                setError(ErrorHandler.getErrorMessage(t));
            }
        });
    }

    public void likeComment(Long commentId) {
        AppLogger.d("CommentViewModel", "Like en comentario: " + commentId);

        apiService.likeComment(commentId).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                if (response.isSuccessful()) {
                    AppLogger.d("CommentViewModel", "Like agregado exitosamente");
                }
            }

            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                AppLogger.e("CommentViewModel", "Error al dar like: " + t.getMessage());
            }
        });
    }

    private void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    private void setError(String message) {
        errorMessage.setValue(message);
        AppLogger.e("CommentViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<List<Comment>> getComments() { return comments; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getCommentAdded() { return commentAdded; }
}
