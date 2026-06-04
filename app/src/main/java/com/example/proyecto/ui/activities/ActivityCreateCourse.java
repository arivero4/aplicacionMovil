package com.example.proyecto.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.proyecto.R;
import com.example.proyecto.databinding.ActivityCreateCourseBinding;
import com.example.proyecto.model.Course;
import com.example.proyecto.ui.viewmodels.CreateCourseViewModel;
import com.google.android.material.snackbar.Snackbar;

public class ActivityCreateCourse extends AppCompatActivity {

    private ActivityCreateCourseBinding binding;
    private CreateCourseViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateCourseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(CreateCourseViewModel.class);

        setupToolbar();
        setupListeners();
        observeViewModel();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarCreate);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Nuevo Curso");
        }
        binding.toolbarCreate.setNavigationOnClickListener(v -> handleBack());
    }

    private void setupListeners() {
        binding.btnSaveCourse.setOnClickListener(v -> {
            String title       = binding.etCourseTitle.getText().toString().trim();
            String description = binding.etCourseDescription.getText().toString().trim();
            String category    = binding.etCourseCategory.getText().toString().trim();
            String imageUrl    = binding.etCourseImage.getText().toString().trim();

            if (validateInput(title, description, category)) {
                Course newCourse = new Course(null, title, description, category, null, imageUrl, 0);
                viewModel.createCourse(newCourse);
            }
        });
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBarCreate.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSaveCourse.setEnabled(!isLoading);
        });

        // Cuando se crea exitosamente → ir a ManageCourseActivity con el ID real
        viewModel.getCreatedCourse().observe(this, created -> {
            if (created == null) return;
            Snackbar.make(binding.getRoot(),
                    "✅ Curso creado. ¡Ahora agrega módulos y lecciones!",
                    Snackbar.LENGTH_SHORT).show();

            binding.getRoot().postDelayed(() -> {
                setResult(RESULT_OK);
                // Abrir ManageCourse directamente con el ID del curso recién creado
                Intent intent = new Intent(this, ManageCourseActivity.class);
                intent.putExtra("courseId",   created.getId());
                intent.putExtra("courseName", created.getTitle());
                // Limpiar el back stack para que el botón atrás vuelva al Dashboard
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
            }, 800);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) showError(error);
        });
    }

    private void showError(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG)
                .setAction("REINTENTAR", v -> binding.btnSaveCourse.performClick())
                .show();
    }

    private boolean validateInput(String title, String description, String category) {
        boolean valid = true;
        if (title.isEmpty()) {
            binding.etCourseTitle.setError(getString(R.string.error_field_required));
            valid = false;
        }
        if (description.isEmpty()) {
            binding.etCourseDescription.setError(getString(R.string.error_field_required));
            valid = false;
        }
        if (category.isEmpty()) {
            binding.etCourseCategory.setError(getString(R.string.error_field_required));
            valid = false;
        }
        return valid;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        handleBack();
    }

    private void handleBack() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
