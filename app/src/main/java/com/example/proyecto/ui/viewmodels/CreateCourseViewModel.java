package com.example.proyecto.ui.viewmodels;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.data.repository.CourseRepository;
import com.example.proyecto.model.Course;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.concurrent.Executors;

public class CreateCourseViewModel extends AndroidViewModel {
    private CourseRepository repository;
    private AppDatabase db;
    private MutableLiveData<Boolean> isLoading    = new MutableLiveData<>(false);
    private MutableLiveData<Course>  createdCourse = new MutableLiveData<>(); // devuelve el curso con ID
    private MutableLiveData<Boolean> createSuccess = new MutableLiveData<>();
    private MutableLiveData<String>  errorMessage  = new MutableLiveData<>();

    public CreateCourseViewModel(@NonNull Application application) {
        super(application);
        this.repository = new CourseRepository(application);
        this.db = AppDatabase.getInstance(application);
    }

    public void createCourse(Course course) {
        if (course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            errorMessage.setValue("El título es requerido");
            return;
        }
        isLoading.setValue(true);

        // Asigna instructor desde la sesión activa
        SharedPrefManager prefs = SharedPrefManager.getInstance(getApplication());
        String username = prefs.getUsername();
        long   userId   = prefs.getUserIdLong();
        course.setInstructorName(username != null ? username : "Instructor");

        repository.createCourseForInstructor(course, userId).observeForever(created -> {
            isLoading.setValue(false);
            if (created != null) {
                createdCourse.setValue(created); // incluye el ID generado
                createSuccess.setValue(true);
            } else {
                errorMessage.setValue("Error al guardar el curso");
            }
        });
    }

    public void updateCourse(Course course) {
        if (course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            errorMessage.setValue("El título es requerido");
            return;
        }
        isLoading.setValue(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            CourseEntity e = new CourseEntity();
            e.id            = course.getId();
            e.name          = course.getTitle();
            e.description   = course.getDescription();
            e.category      = course.getCategory();
            e.instructorName = course.getInstructorName();
            e.imageUrl      = course.getImageUrl();
            e.progress      = course.getProgress();
            db.courseDao().updateCourse(e);
            new Handler(Looper.getMainLooper()).post(() -> {
                isLoading.setValue(false);
                createSuccess.setValue(true);
            });
        });
    }

    public void deleteCourse(long courseId) {
        Executors.newSingleThreadExecutor().execute(() ->
                db.courseDao().deleteCourseById(courseId));
    }

    public LiveData<Boolean> getIsLoading()    { return isLoading; }
    public LiveData<Course>  getCreatedCourse() { return createdCourse; }
    public LiveData<Boolean> getCreateSuccess() { return createSuccess; }
    public LiveData<String>  getErrorMessage()  { return errorMessage; }
}
