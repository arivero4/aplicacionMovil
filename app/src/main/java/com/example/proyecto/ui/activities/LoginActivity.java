package com.example.proyecto.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.proyecto.MainActivity;
import com.example.proyecto.R;
import com.example.proyecto.data.local.AppDatabase;
import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.data.local.entities.EnrollmentEntity;
import com.example.proyecto.databinding.ActivityLoginBinding;
import com.example.proyecto.ui.viewmodels.LoginViewModel;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.List;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private LoginViewModel loginViewModel;
    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        prefManager = SharedPrefManager.getInstance(this);

        observeViewModel();
        checkExistingSession();
        loadRememberedEmail();
        setupListeners();
    }

    /** Va directo a Main SOLO si SharedPrefs tiene sesión válida */
    private void checkExistingSession() {
        if (prefManager.isLoggedIn()) {
            navigateToMain();
        }
        // NO verificar Room aquí: el logout solo limpia SharedPrefs intencionalmente
    }

    /** Pre-rellena el email si el usuario activó "Recordarme" */
    private void loadRememberedEmail() {
        if (prefManager.isRememberMeEnabled()) {
            String savedEmail = prefManager.getSavedEmail();
            if (!savedEmail.isEmpty()) {
                binding.etUsername.setText(savedEmail);
                binding.cbRememberMe.setChecked(true);
                // Posicionar el cursor al final
                binding.etUsername.setSelection(savedEmail.length());
            }
        }
    }

    private void setupListeners() {
        binding.btnLogin.setOnClickListener(v -> {
            String email    = binding.etUsername.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            boolean remember = binding.cbRememberMe.isChecked();

            // Guardar o limpiar el email según el checkbox
            if (remember) {
                prefManager.saveRememberEmail(email);
            } else {
                prefManager.clearRememberEmail();
            }

            loginViewModel.clearError();
            loginViewModel.login(email, password).observe(this, authResponse -> {
                if (authResponse != null) {
                    Toast.makeText(this,
                            "¡Bienvenido, " + authResponse.getUsername() + "! 👋",
                            Toast.LENGTH_SHORT).show();
                    autoEnrollStudent(prefManager.getUserIdLong());
                    navigateToMain();
                }
            });
        });

        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void observeViewModel() {
        loginViewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnLogin.setEnabled(!isLoading);
        });

        loginViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        });
    }

    private void autoEnrollStudent(long userId) {
        if (userId <= 0) return;
        Executors.newSingleThreadExecutor().execute(() -> {
            // role check: only auto-enroll students (not instructors)
            String role = prefManager.getRole();
            if ("INSTRUCTOR".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role)) return;
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            List<CourseEntity> published = db.courseDao().getPublishedCourses();
            for (CourseEntity course : published) {
                int enrolled = db.enrollmentDao().isEnrolled(userId, course.id);
                if (enrolled == 0) {
                    db.enrollmentDao().insertEnrollment(new EnrollmentEntity(userId, course.id));
                }
            }
        });
    }

    private void navigateToMain() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        finish();
    }
}
