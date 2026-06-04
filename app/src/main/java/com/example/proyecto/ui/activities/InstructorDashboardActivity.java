package com.example.proyecto.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.entities.AnnouncementEntity;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.data.local.entities.EnrollmentEntity;
import com.example.proyecto.data.local.entities.UserEntity;
import com.example.proyecto.databinding.ActivityInstructorDashboardBinding;
import com.example.proyecto.ui.adapters.AnnouncementAdapter;
import com.example.proyecto.ui.adapters.InstructorCourseAdapter;
import com.example.proyecto.ui.adapters.StudentEnrollmentAdapter;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InstructorDashboardActivity extends AppCompatActivity {

    private ActivityInstructorDashboardBinding binding;
    private AppDatabase db;
    private long instructorId;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private InstructorCourseAdapter courseAdapter;
    private StudentEnrollmentAdapter studentAdapter;
    private AnnouncementAdapter announcementAdapter;

    private int currentTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInstructorDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        db = AppDatabase.getInstance(this);
        instructorId = SharedPrefManager.getInstance(this).getUserIdLong();

        setupAdapters();
        setupTabListeners();

        // Reclamar cursos del seeder que no tienen instructor asignado
        executor.execute(() -> {
            db.courseDao().claimUnownedCourses(instructorId);
            mainHandler.post(this::loadCourses);
        });
    }

    private void setupAdapters() {
        courseAdapter = new InstructorCourseAdapter(new InstructorCourseAdapter.OnCourseActionListener() {
            @Override
            public void onEdit(CourseEntity course) {
                // Ir a la pantalla de gestión completa del curso
                Intent i = new Intent(InstructorDashboardActivity.this, ManageCourseActivity.class);
                i.putExtra("courseId", course.id);
                i.putExtra("courseName", course.name);
                startActivity(i);
            }

            @Override
            public void onDelete(CourseEntity course) {
                new AlertDialog.Builder(InstructorDashboardActivity.this)
                        .setTitle("Eliminar curso")
                        .setMessage("¿Eliminar \"" + course.name + "\"?")
                        .setPositiveButton("Eliminar", (d, w) -> executor.execute(() -> {
                            db.courseDao().deleteCourseById(course.id);
                            mainHandler.post(() -> loadCourses());
                        }))
                        .setNegativeButton("Cancelar", null)
                        .show();
            }

            @Override
            public void onTogglePublish(CourseEntity course, boolean isPublished) {
                executor.execute(() -> {
                    db.courseDao().togglePublished(course.id, isPublished);
                    mainHandler.post(() -> loadCourses());
                });
            }
        });

        studentAdapter = new StudentEnrollmentAdapter(student -> {
            Intent i = new Intent(this, StudentProgressActivity.class);
            i.putExtra("studentId", student.userId);
            i.putExtra("studentName", student.studentName);
            startActivity(i);
        });

        announcementAdapter = new AnnouncementAdapter(ann -> executor.execute(() -> {
            db.announcementDao().deleteAnnouncement(ann.id);
            mainHandler.post(this::loadAnnouncements);
        }));

        binding.rvCourses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCourses.setAdapter(courseAdapter);

        binding.rvStudents.setLayoutManager(new LinearLayoutManager(this));
        binding.rvStudents.setAdapter(studentAdapter);

        binding.rvAnnouncements.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAnnouncements.setAdapter(announcementAdapter);
    }

    private void setupTabListeners() {
        binding.btnTabCourses.setOnClickListener(v -> switchTab(0));
        binding.btnTabStudents.setOnClickListener(v -> switchTab(1));
        binding.btnTabAnnouncements.setOnClickListener(v -> switchTab(2));
        binding.btnTabStats.setOnClickListener(v -> switchTab(3));

        binding.fabAddCourse.setOnClickListener(v -> {
            Intent i = new Intent(this, ActivityCreateCourse.class);
            startActivityForResult(i, 100);
        });

        binding.fabAddAnnouncement.setOnClickListener(v -> showCreateAnnouncementDialog());
    }

    private void switchTab(int tab) {
        currentTab = tab;
        binding.sectionCourses.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        binding.sectionStudents.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        binding.sectionAnnouncements.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
        binding.sectionStats.setVisibility(tab == 3 ? View.VISIBLE : View.GONE);

        // Reset tab backgrounds
        binding.btnTabCourses.setBackgroundResource(tab == 0 ? com.example.proyecto.R.drawable.tab_selected_bg : android.R.color.transparent);
        binding.btnTabStudents.setBackgroundResource(tab == 1 ? com.example.proyecto.R.drawable.tab_selected_bg : android.R.color.transparent);
        binding.btnTabAnnouncements.setBackgroundResource(tab == 2 ? com.example.proyecto.R.drawable.tab_selected_bg : android.R.color.transparent);
        binding.btnTabStats.setBackgroundResource(tab == 3 ? com.example.proyecto.R.drawable.tab_selected_bg : android.R.color.transparent);

        switch (tab) {
            case 0: loadCourses(); break;
            case 1: loadStudents(); break;
            case 2: loadAnnouncements(); break;
            case 3: loadStats(); break;
        }
    }

    private void loadCourses() {
        executor.execute(() -> {
            List<CourseEntity> courses = db.courseDao().getCoursesByInstructor(instructorId);
            // Update enrollment counts
            for (CourseEntity c : courses) {
                int count = db.enrollmentDao().countByCourse(c.id);
                if (count != c.enrollmentCount) {
                    db.courseDao().updateEnrollmentCount(c.id, count);
                    c.enrollmentCount = count;
                }
                c.totalLessons = db.lessonDao().getTotalLessonsByCourse(c.id);
            }
            mainHandler.post(() -> {
                courseAdapter.setCourses(courses);
                binding.tvEmptyCourses.setVisibility(courses.isEmpty() ? View.VISIBLE : View.GONE);
                binding.rvCourses.setVisibility(courses.isEmpty() ? View.GONE : View.VISIBLE);
            });
        });
    }

    private void loadStudents() {
        executor.execute(() -> {
            List<CourseEntity> myCourses = db.courseDao().getCoursesByInstructor(instructorId);
            List<StudentEnrollmentAdapter.StudentItem> items = new ArrayList<>();

            for (CourseEntity course : myCourses) {
                List<EnrollmentEntity> enrollments = db.enrollmentDao().getEnrollmentsByCourse(course.id);
                for (EnrollmentEntity enr : enrollments) {
                    UserEntity user = db.userDao().getUserById(enr.userId);
                    if (user != null) {
                        int completed = db.userProgressDao().getCompletedLessonsByCourse(enr.userId, course.id);
                        int total = db.userProgressDao().getTotalLessonsByCourse(course.id);
                        int progress = total > 0 ? (int) ((completed * 100.0) / total) : 0;
                        items.add(new StudentEnrollmentAdapter.StudentItem(
                                user.id, course.id, user.username, course.name, progress));
                    }
                }
            }

            mainHandler.post(() -> {
                studentAdapter.setStudents(items);
                binding.tvEmptyStudents.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                binding.rvStudents.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
            });
        });
    }

    private void loadAnnouncements() {
        executor.execute(() -> {
            List<AnnouncementEntity> all = db.announcementDao().getAnnouncementsByInstructor(instructorId);
            mainHandler.post(() -> {
                announcementAdapter.setAnnouncements(all);
                binding.tvEmptyAnnouncements.setVisibility(all.isEmpty() ? View.VISIBLE : View.GONE);
                binding.rvAnnouncements.setVisibility(all.isEmpty() ? View.GONE : View.VISIBLE);
            });
        });
    }

    private void loadStats() {
        executor.execute(() -> {
            List<CourseEntity> myCourses = db.courseDao().getCoursesByInstructor(instructorId);

            // Contar estudiantes únicos inscritos en cualquiera de mis cursos
            java.util.Set<Long> uniqueStudents = new java.util.HashSet<>();
            int totalLessons = 0;
            int totalCompletedAll = 0;
            int totalLessonsForRate = 0;

            for (CourseEntity c : myCourses) {
                // Contar lecciones del curso
                int lessonsInCourse = db.lessonDao().getTotalLessonsByCourse(c.id);
                totalLessons += lessonsInCourse;

                // Estudiantes únicos
                List<EnrollmentEntity> enrollments = db.enrollmentDao().getEnrollmentsByCourse(c.id);
                for (EnrollmentEntity enr : enrollments) {
                    uniqueStudents.add(enr.userId);
                    totalCompletedAll += db.userProgressDao().getCompletedLessonsByCourse(enr.userId, c.id);
                    totalLessonsForRate += lessonsInCourse;
                }
            }

            int totalStudents = uniqueStudents.size();

            // Promedio de quizzes de MIS cursos
            List<com.example.proyecto.data.local.entities.QuizResultEntity> allResults = db.quizDao().getAllResults();
            double avgScore = 0;
            if (!allResults.isEmpty()) {
                double sum = 0;
                for (com.example.proyecto.data.local.entities.QuizResultEntity r : allResults) sum += r.score;
                avgScore = sum / allResults.size();
            }

            int completionRate = totalLessonsForRate > 0
                    ? (int) ((totalCompletedAll * 100.0) / totalLessonsForRate) : 0;

            final int fStudents     = totalStudents;
            final int fLessons      = totalLessons;
            final int fCompletion   = completionRate;
            final double fAvgScore  = avgScore;
            final int fCourses      = myCourses.size();

            mainHandler.post(() -> {
                binding.tvStatTotalStudents.setText(fStudents + " estudiante(s)");
                binding.tvStatTotalLessons.setText(fLessons + " lección(es) en " + fCourses + " curso(s)");
                binding.tvStatCompletionRate.setText(fCompletion + "%");
                binding.tvStatAvgScore.setText(String.format("%.1f", fAvgScore));
                binding.tvStatTopLesson.setText(fStudents > 0 ? fStudents + " alumno(s) activo(s)" : "Sin estudiantes aún");
            });
        });
    }

    private void showCreateAnnouncementDialog() {
        View dialogView = getLayoutInflater().inflate(android.R.layout.activity_list_item, null);
        // Simple dialog with two EditTexts
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nuevo Anuncio");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        final EditText etTitle = new EditText(this);
        etTitle.setHint("Título del anuncio");
        layout.addView(etTitle);

        final EditText etContent = new EditText(this);
        etContent.setHint("Contenido del anuncio");
        etContent.setMinLines(3);
        layout.addView(etContent);

        builder.setView(layout);
        builder.setPositiveButton("Publicar", (d, w) -> {
            String title = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();
            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }
            // Use first course for now if instructorId is known; we'll use 0 to mean general
            executor.execute(() -> {
                List<CourseEntity> myCourses = db.courseDao().getCoursesByInstructor(instructorId);
                long courseId = myCourses.isEmpty() ? 0 : myCourses.get(0).id;
                AnnouncementEntity ann = new AnnouncementEntity(courseId, instructorId, title, content);
                db.announcementDao().insertAnnouncement(ann);
                mainHandler.post(() -> {
                    Toast.makeText(this, "Anuncio publicado", Toast.LENGTH_SHORT).show();
                    loadAnnouncements();
                });
            });
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            loadCourses();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        switchTab(currentTab);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
