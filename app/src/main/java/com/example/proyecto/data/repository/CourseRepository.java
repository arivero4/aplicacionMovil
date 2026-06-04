package com.example.proyecto.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.dao.CourseDao;
import com.example.proyecto.data.local.dao.UserProgressDao;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.model.Course;
import com.example.proyecto.utils.AppLogger;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CourseRepository {
    private static final String TAG = "CourseRepository";
    private CourseDao courseDao;
    private UserProgressDao userProgressDao;
    private long currentUserId;
    private ExecutorService executor;
    private Handler mainHandler;

    public CourseRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.courseDao       = db.courseDao();
        this.userProgressDao = db.userProgressDao();
        this.currentUserId   = SharedPrefManager.getInstance(context).getUserIdLong();
        this.executor        = Executors.newSingleThreadExecutor();
        this.mainHandler     = new Handler(Looper.getMainLooper());
    }

    // Obtener todos los cursos desde Room
    public LiveData<List<Course>> getCourses() {
        MutableLiveData<List<Course>> result = new MutableLiveData<>();
        executor.execute(() -> {
            List<CourseEntity> entities = courseDao.getAllCourses();
            List<Course> courses = toCourseList(entities); // en hilo background
            mainHandler.post(() -> result.setValue(courses));
        });
        return result;
    }

    // Buscar cursos por texto
    public LiveData<List<Course>> searchCourses(String query) {
        MutableLiveData<List<Course>> result = new MutableLiveData<>();
        executor.execute(() -> {
            List<CourseEntity> entities = courseDao.searchCourses(query);
            List<Course> courses = toCourseList(entities);
            mainHandler.post(() -> result.setValue(courses));
        });
        return result;
    }

    // Filtrar por categoría y/o dificultad
    public LiveData<List<Course>> filterCourses(String category, String difficulty) {
        MutableLiveData<List<Course>> result = new MutableLiveData<>();
        executor.execute(() -> {
            List<CourseEntity> entities;
            if (category != null && !category.isEmpty()) {
                entities = courseDao.getCoursesByCategory(category);
            } else if (difficulty != null && !difficulty.isEmpty()) {
                entities = courseDao.getCoursesByDifficulty(difficulty);
            } else {
                entities = courseDao.getAllCourses();
            }
            List<Course> courses = toCourseList(entities);
            mainHandler.post(() -> result.setValue(courses));
        });
        return result;
    }

    // Crear un nuevo curso en Room
    public LiveData<Course> createCourse(Course course) {
        MutableLiveData<Course> result = new MutableLiveData<>();
        executor.execute(() -> {
            CourseEntity entity = toEntity(course);
            long newId = courseDao.insertCourse(entity);
            course.setId(newId);
            AppLogger.d(TAG, "Curso creado con id: " + newId);
            mainHandler.post(() -> result.setValue(course));
        });
        return result;
    }

    // Obtener un curso por id
    public LiveData<Course> getCourseById(long courseId) {
        MutableLiveData<Course> result = new MutableLiveData<>();
        executor.execute(() -> {
            CourseEntity entity = courseDao.getCourseById(courseId);
            Course course = entity != null ? toCourse(entity) : null; // en background
            mainHandler.post(() -> result.setValue(course));
        });
        return result;
    }

    // Crear curso guardando instructorId — devuelve el curso con el ID generado
    public LiveData<Course> createCourseForInstructor(Course course, long instructorId) {
        MutableLiveData<Course> result = new MutableLiveData<>();
        executor.execute(() -> {
            CourseEntity entity = toEntity(course);
            entity.instructorId  = instructorId;
            entity.isPublished   = true;
            long newId = courseDao.insertCourse(entity);
            course.setId(newId);
            AppLogger.d(TAG, "Curso creado id=" + newId + " instructorId=" + instructorId);
            mainHandler.post(() -> result.setValue(course));
        });
        return result;
    }

    // Actualizar curso
    public void updateCourse(Course course) {
        executor.execute(() -> {
            courseDao.updateCourse(toEntity(course));
            AppLogger.d(TAG, "Curso actualizado: " + course.getId());
        });
    }

    // Eliminar curso
    public void deleteCourse(long courseId) {
        executor.execute(() -> {
            courseDao.deleteCourseById(courseId);
            AppLogger.d(TAG, "Curso eliminado: " + courseId);
        });
    }

    public void setFavorite(Long courseId, boolean isFavorite) {
        executor.execute(() -> courseDao.setFavorite(courseId, isFavorite));
    }

    public LiveData<List<Course>> getFavoriteCourses() {
        MutableLiveData<List<Course>> result = new MutableLiveData<>();
        executor.execute(() -> {
            List<CourseEntity> entities = courseDao.getFavoriteCourses();
            List<Course> courses = toCourseList(entities);
            mainHandler.post(() -> result.setValue(courses));
        });
        return result;
    }

    public void updateProgress(long courseId, int completed, int total) {
        executor.execute(() -> {
            int pct = total > 0 ? (completed * 100 / total) : 0;
            courseDao.updateProgress(courseId, completed, total, pct);
        });
    }

    // Paginación local
    public LiveData<List<Course>> getCoursesPaginated(int page, int pageSize) {
        MutableLiveData<List<Course>> result = new MutableLiveData<>();
        executor.execute(() -> {
            List<CourseEntity> all = courseDao.getAllCourses();
            int from = page * pageSize;
            int to = Math.min(from + pageSize, all.size());
            List<CourseEntity> paged = (from < all.size()) ? all.subList(from, to) : new ArrayList<>();
            List<Course> courses = toCourseList(paged);
            mainHandler.post(() -> result.setValue(courses));
        });
        return result;
    }

    // --- Conversión entre Course y CourseEntity ---

    private CourseEntity toEntity(Course c) {
        CourseEntity e = new CourseEntity();
        if (c.getId() != null) e.id = c.getId();
        e.name           = c.getTitle();
        e.description    = c.getDescription();
        e.category       = c.getCategory();
        e.instructorName = c.getInstructorName();
        e.imageUrl       = c.getImageUrl();
        e.progress       = c.getProgress();
        return e;
    }

    /**
     * Convierte entidad a Course calculando el progreso REAL del usuario actual.
     * Esto asegura que la barra de progreso siempre refleje las lecciones completadas.
     */
    private Course toCourse(CourseEntity e) {
        // Calcular progreso real desde UserLessonProgress
        int total     = userProgressDao.getTotalLessonsByCourse(e.id);
        int completed = currentUserId > 0
                ? userProgressDao.getCompletedLessonsByCourse(currentUserId, e.id)
                : 0;
        int progressPercent = (total > 0) ? (completed * 100 / total) : 0;

        // Si el progreso cambió, actualizarlo en la BD
        if (progressPercent != e.progress) {
            courseDao.updateProgress(e.id, completed, total, progressPercent);
            e.progress = progressPercent;
        }

        Course c = new Course(e.id, e.name, e.description, e.category,
                e.instructorName, e.imageUrl, progressPercent);
        c.setFavorite(e.isFavorite);
        AppLogger.d(TAG, "Curso '" + e.name + "' progreso: " + completed + "/" + total + " = " + progressPercent + "%");
        return c;
    }

    private List<Course> toCourseList(List<CourseEntity> entities) {
        List<Course> courses = new ArrayList<>();
        for (CourseEntity e : entities) courses.add(toCourse(e));
        return courses;
    }
}
