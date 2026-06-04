package com.example.proyecto.ui.activities;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.proyecto.R;
import com.example.proyecto.databinding.ActivityRegisterBinding;
import com.example.proyecto.model.RegisterRequest;
import com.example.proyecto.ui.viewmodels.RegisterViewModel;
import com.google.android.material.snackbar.Snackbar;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private RegisterViewModel registerViewModel;
    private boolean isInstructorSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        registerViewModel = new ViewModelProvider(this).get(RegisterViewModel.class);

        setupRoleCards();
        setupListeners();
        observeViewModel();
    }

    private void setupRoleCards() {
        // Default: student selected
        binding.cardStudent.setStrokeColor(getResources().getColor(R.color.primary_color, getTheme()));
        binding.cardInstructor.setStrokeColor(android.graphics.Color.parseColor("#E0E0E0"));

        binding.cardStudent.setOnClickListener(v -> selectStudent());
        binding.cardInstructor.setOnClickListener(v -> selectInstructor());
    }

    private void selectStudent() {
        isInstructorSelected = false;
        binding.rbStudent.setChecked(true);
        binding.cardStudent.setStrokeColor(getResources().getColor(R.color.primary_color, getTheme()));
        binding.cardInstructor.setStrokeColor(android.graphics.Color.parseColor("#E0E0E0"));
    }

    private void selectInstructor() {
        isInstructorSelected = true;
        binding.rbInstructor.setChecked(true);
        binding.cardInstructor.setStrokeColor(getResources().getColor(R.color.primary_color, getTheme()));
        binding.cardStudent.setStrokeColor(android.graphics.Color.parseColor("#E0E0E0"));
    }

    private void setupListeners() {
        binding.btnRegister.setOnClickListener(v -> {
            String username = binding.etRegUsername.getText().toString().trim();
            String email = binding.etRegEmail.getText().toString().trim();
            String password = binding.etRegPassword.getText().toString().trim();
            String confirmPassword = binding.etRegConfirmPassword.getText().toString().trim();
            String role = isInstructorSelected ? "INSTRUCTOR" : "ESTUDIANTE";

            if (validateInput(username, email, password, confirmPassword)) {
                RegisterRequest request = new RegisterRequest(username, email, password, role);
                registerViewModel.register(request);
            }
        });

        binding.tvBackToLogin.setOnClickListener(v -> handleBack());
    }

    private void observeViewModel() {
        registerViewModel.getIsLoading().observe(this, isLoading -> {
            binding.btnRegister.setEnabled(!isLoading);
        });

        registerViewModel.getRegisterSuccess().observe(this, success -> {
            if (success != null && success) {
                Snackbar.make(binding.getRoot(), "Registro exitoso. Inicia sesión.", Snackbar.LENGTH_LONG).show();
                binding.getRoot().postDelayed(this::finish, 1500);
            }
        });

        registerViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                showError(error);
            }
        });
    }

    private void showError(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
    }

    private boolean validateInput(String username, String email, String password, String confirmPassword) {
        boolean isValid = true;
        if (username.isEmpty()) {
            binding.etRegUsername.setError(getString(R.string.error_field_required));
            isValid = false;
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etRegEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }
        if (password.length() < 6) {
            binding.etRegPassword.setError(getString(R.string.error_short_password));
            isValid = false;
        }
        if (!password.equals(confirmPassword)) {
            binding.etRegConfirmPassword.setError("Las contraseñas no coinciden");
            isValid = false;
        }
        return isValid;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        handleBack();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            handleBack();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void handleBack() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
