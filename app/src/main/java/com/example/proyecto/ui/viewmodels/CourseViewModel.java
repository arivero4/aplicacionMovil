package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.proyecto.data.repository.CourseRepository;
import com.example.proyecto.model.Course;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.ErrorHandler;
import java.util.List;

public class CourseViewModel extends AndroidViewModel {
    private CourseRepository repository;
    private MutableLiveData<List<Course>> courses = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<List<Course>> searchResults = new MutableLiveData<>();
    private MutableLiveData<List<Course>> favorites = new MutableLiveData<>();
    private MutableLiveData<Integer> currentPage = new MutableLiveData<>(0);
    private MutableLiveData<Boolean> hasMorePages = new MutableLiveData<>(true);
    private MutableLiveData<String> currentSearchQuery = new MutableLiveData<>();

    private static final int PAGE_SIZE = 10;

    public CourseViewModel(@NonNull Application application) {
        super(application);
        repository = new CourseRepository(application.getApplicationContext());
    }

    public void loadCourses() {
        setLoading(true);
        clearError();
        AppLogger.d("CourseViewModel", "Cargando cursos");

        repository.getCourses().observeForever(list -> {
            setLoading(false);
            if (list != null) {
                courses.setValue(list);
                AppLogger.d("CourseViewModel", "Cursos cargados: " + list.size());
            } else {
                setError("No se pudieron cargar los cursos. Verifica tu conexión");
            }
        });
    }

    public void loadCoursesPaginated(int page) {
        setLoading(true);
        clearError();
        currentPage.setValue(page);
        AppLogger.d("CourseViewModel", "Cargando página: " + page);

        repository.getCoursesPaginated(page, PAGE_SIZE).observeForever(list -> {
            setLoading(false);
            if (list != null) {
                courses.setValue(list);
                hasMorePages.setValue(list.size() == PAGE_SIZE);
            } else {
                setError("Error al cargar los cursos");
            }
        });
    }

    public void searchCourses(String query) {
        if (query == null || query.trim().isEmpty()) {
            loadCourses();
            return;
        }

        setLoading(true);
        clearError();
        currentSearchQuery.setValue(query);
        AppLogger.d("CourseViewModel", "Buscando: " + query);

        repository.searchCourses(query).observeForever(list -> {
            setLoading(false);
            if (list != null) {
                searchResults.setValue(list);
                AppLogger.d("CourseViewModel", "Resultados encontrados: " + list.size());
            } else {
                setError("No se encontraron resultados");
            }
        });
    }

    public void filterCourses(String category, String difficulty) {
        setLoading(true);
        clearError();
        AppLogger.d("CourseViewModel", "Filtrando por: " + category + ", " + difficulty);

        repository.filterCourses(category, difficulty).observeForever(list -> {
            setLoading(false);
            if (list != null) {
                courses.setValue(list);
            } else {
                setError("Error al filtrar los cursos");
            }
        });
    }

    public void toggleFavorite(Course course) {
        boolean newFav = !course.isFavorite();
        course.setFavorite(newFav);
        repository.setFavorite(course.getId(), newFav);
        AppLogger.d("CourseViewModel", "Favorito " + (newFav ? "agregado" : "quitado") + ": " + course.getId());
        loadCourses();
    }

    public void loadFavorites() {
        setLoading(true);
        clearError();
        repository.getFavoriteCourses().observeForever(list -> {
            setLoading(false);
            if (list != null) favorites.setValue(list);
            else setError("No se pudieron cargar los favoritos");
        });
    }

    private void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    private void setError(String message) {
        errorMessage.setValue(message);
        AppLogger.e("CourseViewModel", message);
    }

    private void clearError() {
        errorMessage.setValue(null);
    }

    public LiveData<List<Course>> getCourses() {
        return courses;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<List<Course>> getSearchResults() {
        return searchResults;
    }

    public LiveData<List<Course>> getFavorites() {
        return favorites;
    }

    public LiveData<Integer> getCurrentPage() {
        return currentPage;
    }

    public LiveData<Boolean> getHasMorePages() {
        return hasMorePages;
    }

    public LiveData<String> getCurrentSearchQuery() {
        return currentSearchQuery;
    }
}
