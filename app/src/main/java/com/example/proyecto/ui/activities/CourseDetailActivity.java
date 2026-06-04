package com.example.proyecto.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.proyecto.R;
import com.example.proyecto.databinding.ActivityCourseDetailBinding;
import com.example.proyecto.model.Course;
import com.example.proyecto.model.Lesson;
import com.example.proyecto.model.Module;
import com.example.proyecto.ui.adapters.LessonAdapter;
import com.example.proyecto.ui.adapters.ModuleAdapter;
import com.example.proyecto.ui.viewmodels.CourseDetailViewModel;

public class CourseDetailActivity extends AppCompatActivity implements
        LessonAdapter.OnLessonClickListener,
        ModuleAdapter.OnQuizClickListener {

    private ActivityCourseDetailBinding binding;
    private CourseDetailViewModel viewModel;
    private Course course;
    private static final int REQUEST_LESSON = 200;
    private static final int REQUEST_QUIZ   = 201;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        course = (Course) getIntent().getSerializableExtra("course");
        if (course == null) { finish(); return; }

        setupToolbar();
        setupData();
        viewModel = new ViewModelProvider(this).get(CourseDetailViewModel.class);
        observeViewModel();
        viewModel.loadCourseModules(course.getId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar módulos para reflejar progreso actualizado
        if (viewModel != null && course != null) {
            viewModel.loadCourseModules(course.getId());
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarDetail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(course.getTitle());
        }
        binding.collapsingToolbar.setTitle(course.getTitle());
    }

    private void setupData() {
        binding.tvDetailDescription.setText(course.getDescription());
        Glide.with(this)
                .load(course.getImageUrl())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .centerCrop()
                .into(binding.ivDetailCourseImage);
    }

    private void observeViewModel() {
        viewModel.getModules().observe(this, modules -> {
            if (modules == null) return;

            ModuleAdapter adapter = new ModuleAdapter(modules, this, this);
            binding.rvModules.setLayoutManager(new LinearLayoutManager(this));
            binding.rvModules.setAdapter(adapter);

            // Calcular stats totales
            int totalLessons = 0, completedLessons = 0;
            for (Module m : modules) {
                totalLessons += m.getTotalLessons();
                completedLessons += m.getCompletedLessons();
            }
            binding.tvModuleCount.setText(String.valueOf(modules.size()));
            binding.tvLessonCountDetail.setText(completedLessons + "/" + totalLessons);
            binding.tvQuizCount.setText(String.valueOf(modules.size()));
        });

        viewModel.getCourseStats().observe(this, stats -> {
            // stats[0]=módulos, stats[1]=totalLecciones, stats[2]=completadas
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onLessonClick(Lesson lesson) {
        // No abrir si está bloqueada
        if (lesson.isLocked()) {
            Toast.makeText(this, "🔒 Completa la lección anterior primero", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, LessonActivity.class);
        intent.putExtra("lesson", lesson);
        startActivityForResult(intent, REQUEST_LESSON);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void onQuizClick(Module module) {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra("module_id", module.getId());
        startActivityForResult(intent, REQUEST_QUIZ);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Al volver de lección o quiz, recargar módulos automáticamente
        if (requestCode == REQUEST_LESSON || requestCode == REQUEST_QUIZ) {
            viewModel.loadCourseModules(course.getId());
        }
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
