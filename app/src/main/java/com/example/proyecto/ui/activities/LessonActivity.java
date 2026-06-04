package com.example.proyecto.ui.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.entities.PracticeExercise;
import com.example.proyecto.data.local.entities.UserLessonProgress;
import com.example.proyecto.databinding.ActivityLessonBinding;
import com.example.proyecto.databinding.ItemPracticeExerciseBinding;
import com.example.proyecto.model.Lesson;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.List;
import java.util.concurrent.Executors;

public class LessonActivity extends AppCompatActivity {

    private ActivityLessonBinding binding;
    private Lesson lesson;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLessonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        lesson = (Lesson) getIntent().getSerializableExtra("lesson");
        if (lesson == null) { finish(); return; }

        currentUserId = SharedPrefManager.getInstance(this).getUserIdLong();

        setupToolbar();
        displayContent();
        checkIfCompletedByUser();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarLesson);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(lesson.getTitle());
        }
    }

    private void displayContent() {
        binding.tvLessonTitle.setText(lesson.getTitle());
        binding.tvLessonContent.setText(lesson.getContent());
        binding.btnMarkComplete.setOnClickListener(v -> markAsCompleted());
        loadExercises();
    }

    private void loadExercises() {
        long lessonId = lesson.getId() != null ? lesson.getId() : -1;
        if (lessonId == -1) return;

        Executors.newSingleThreadExecutor().execute(() -> {
            List<PracticeExercise> exercises = AppDatabase.getInstance(this)
                    .practiceExerciseDao()
                    .getExercisesByLesson(lessonId);
            runOnUiThread(() -> {
                binding.exercisesContainer.removeAllViews(); // limpiar antes de llenar
                if (exercises.isEmpty()) {
                    binding.exercisesSection.setVisibility(View.GONE);
                    return;
                }
                binding.exercisesSection.setVisibility(View.VISIBLE);
                for (PracticeExercise ex : exercises) {
                    addExerciseCard(ex);
                }
            });
        });
    }

    private void addExerciseCard(PracticeExercise ex) {
        ItemPracticeExerciseBinding card = ItemPracticeExerciseBinding.inflate(
                LayoutInflater.from(this), binding.exercisesContainer, false);

        card.tvExerciseTitle.setText(ex.title);
        card.tvInstructions.setText(ex.instructions);
        card.tvCodeExample.setText(ex.codeExample);
        card.tvExpectedOutput.setText(ex.expectedOutput);

        String diffLabel = ex.difficulty == 1 ? "Fácil" : ex.difficulty == 2 ? "Medio" : "Difícil";
        card.tvDifficultyBadge.setText(diffLabel);

        // Toggle pista
        card.btnShowHint.setOnClickListener(v -> {
            boolean visible = card.tvHint.getVisibility() == View.VISIBLE;
            card.tvHint.setVisibility(visible ? View.GONE : View.VISIBLE);
            card.tvHint.setText(ex.hint);
            card.btnShowHint.setText(visible ? "💡 Ver pista" : "💡 Ocultar pista");
        });

        // Toggle explicación
        card.btnShowExplanation.setOnClickListener(v -> {
            boolean visible = card.tvExplanation.getVisibility() == View.VISIBLE;
            card.tvExplanation.setVisibility(visible ? View.GONE : View.VISIBLE);
            card.tvExplanation.setText(ex.explanation);
            card.btnShowExplanation.setText(visible ? "📖 Ver explicación" : "📖 Ocultar explicación");
        });

        binding.exercisesContainer.addView(card.getRoot());
    }

    /** Revisa si ESTE usuario ya completó ESTA lección */
    private void checkIfCompletedByUser() {
        if (currentUserId == -1) return;
        Executors.newSingleThreadExecutor().execute(() -> {
            int count = AppDatabase.getInstance(this)
                    .userProgressDao()
                    .isLessonCompleted(currentUserId, lesson.getId());
            runOnUiThread(() -> {
                if (count > 0) {
                    binding.btnMarkComplete.setText("✅ Ya completaste esta lección");
                    binding.btnMarkComplete.setEnabled(false);
                }
            });
        });
    }

    /** Guarda el progreso asociado al usuario actual */
    private void markAsCompleted() {
        if (currentUserId == -1) {
            Toast.makeText(this, "Sesión no válida", Toast.LENGTH_SHORT).show();
            return;
        }
        Executors.newSingleThreadExecutor().execute(() -> {
            UserLessonProgress progress = new UserLessonProgress(currentUserId, lesson.getId());
            AppDatabase.getInstance(this).userProgressDao().markLessonCompleted(progress);
            runOnUiThread(() -> {
                binding.btnMarkComplete.setText("✅ Ya completaste esta lección");
                binding.btnMarkComplete.setEnabled(false);
                Toast.makeText(this, "¡Lección completada! Sigue así 🎉", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
            });
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
