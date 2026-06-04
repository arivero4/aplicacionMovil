package com.example.proyecto.ui.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.R;
import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.data.local.entities.EnrollmentEntity;
import com.example.proyecto.data.local.entities.LessonEntity;
import com.example.proyecto.data.local.entities.ModuleEntity;
import com.example.proyecto.data.local.entities.QuizResultEntity;
import com.example.proyecto.data.local.entities.UserEntity;
import com.example.proyecto.databinding.ActivityStudentProgressBinding;
import com.example.proyecto.utils.SharedPrefManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudentProgressActivity extends AppCompatActivity {

    private ActivityStudentProgressBinding binding;
    private AppDatabase db;
    private long studentId;
    private long instructorId;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentProgressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        db = AppDatabase.getInstance(this);
        studentId = getIntent().getLongExtra("studentId", -1);
        instructorId = SharedPrefManager.getInstance(this).getUserIdLong();
        String studentName = getIntent().getStringExtra("studentName");
        if (studentName != null) binding.tvStudentName.setText(studentName);

        loadStudentData();
    }

    private void loadStudentData() {
        executor.execute(() -> {
            UserEntity student = db.userDao().getUserById(studentId);
            if (student == null) {
                mainHandler.post(this::finish);
                return;
            }

            List<CourseEntity> myCourses = db.courseDao().getCoursesByInstructor(instructorId);
            List<String[]> courseProgressItems = new ArrayList<>(); // [courseName, progress%]
            List<String> completedLessonTitles = new ArrayList<>();
            List<QuizResultEntity> quizResults = db.quizDao().getResultsByUser(studentId);

            for (CourseEntity course : myCourses) {
                EnrollmentEntity enr = null;
                for (EnrollmentEntity e : db.enrollmentDao().getEnrollmentsByCourse(course.id)) {
                    if (e.userId == studentId) { enr = e; break; }
                }
                if (enr == null) continue;

                int completed = db.userProgressDao().getCompletedLessonsByCourse(studentId, course.id);
                int total = db.userProgressDao().getTotalLessonsByCourse(course.id);
                int pct = total > 0 ? (int) ((completed * 100.0) / total) : 0;
                courseProgressItems.add(new String[]{course.name, pct + "%", String.valueOf(pct)});

                // Completed lessons for this course
                List<Long> completedIds = db.userProgressDao().getCompletedLessonIds(studentId);
                for (ModuleEntity mod : db.moduleDao().getModulesByCourse(course.id)) {
                    for (LessonEntity lesson : db.lessonDao().getLessonsByModule(mod.id)) {
                        if (completedIds.contains(lesson.id)) {
                            completedLessonTitles.add(lesson.title + " (" + course.name + ")");
                        }
                    }
                }
            }

            mainHandler.post(() -> {
                binding.tvStudentName.setText(student.username);
                binding.tvStudentEmail.setText(student.email != null ? student.email : "");

                // Course progress list
                binding.rvCourseProgress.setLayoutManager(new LinearLayoutManager(this));
                binding.rvCourseProgress.setAdapter(new SimpleStringAdapter(
                        courseProgressItems.stream()
                                .map(a -> a[0] + " — " + a[1])
                                .collect(java.util.stream.Collectors.toList())));

                // Completed lessons list
                binding.rvCompletedLessons.setLayoutManager(new LinearLayoutManager(this));
                binding.rvCompletedLessons.setAdapter(new SimpleStringAdapter(completedLessonTitles));

                // Quiz results
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                List<String> quizLines = new ArrayList<>();
                for (QuizResultEntity r : quizResults) {
                    quizLines.add(r.quizTitle + " — " + String.format("%.1f", r.score) + "% (" + sdf.format(new Date(r.dateTaken)) + ")");
                }
                binding.rvQuizResults.setLayoutManager(new LinearLayoutManager(this));
                binding.rvQuizResults.setAdapter(new SimpleStringAdapter(quizLines));
            });
        });
    }

    /** Simple adapter to display a list of strings in TextViews */
    static class SimpleStringAdapter extends RecyclerView.Adapter<SimpleStringAdapter.VH> {
        private final List<String> items;

        SimpleStringAdapter(List<String> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            tv.setPadding(16, 12, 16, 12);
            tv.setTextSize(14);
            tv.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new VH(tv);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            holder.tv.setText(items.isEmpty() ? "—" : items.get(position));
        }

        @Override
        public int getItemCount() {
            return items.isEmpty() ? 1 : items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tv;
            VH(TextView tv) {
                super(tv);
                this.tv = tv;
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
