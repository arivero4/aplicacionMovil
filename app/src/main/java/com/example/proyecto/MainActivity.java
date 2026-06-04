package com.example.proyecto;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.proyecto.databinding.ActivityMainBinding;
import com.example.proyecto.model.Course;
import com.example.proyecto.ui.activities.ActivityCreateCourse;
import com.example.proyecto.ui.activities.CourseDetailActivity;
import com.example.proyecto.ui.activities.InstructorDashboardActivity;
import com.example.proyecto.ui.activities.LoginActivity;
import com.example.proyecto.ui.activities.ProfileActivity;
import com.example.proyecto.ui.adapters.CourseAdapter;
import com.example.proyecto.ui.viewmodels.CourseViewModel;
import com.example.proyecto.data.repository.AuthRepository;
import com.example.proyecto.utils.SharedPrefManager;

import java.util.List;

public class MainActivity extends AppCompatActivity implements CourseAdapter.OnCourseClickListener {

    private ActivityMainBinding binding;
    private CourseAdapter adapter;
    private CourseViewModel courseViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (SharedPrefManager.getInstance(getApplicationContext()).getToken() == null) {
            navigateToLogin();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        courseViewModel = new ViewModelProvider(this).get(CourseViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupFilters();
        setupListeners();
        observeViewModel();
        courseViewModel.loadCourses();
    }

    @Override
    protected void onResume() {
        super.onResume();
        courseViewModel.loadCourses(); // Refresca al volver de detalle
    }

    private void setupRecyclerView() {
        adapter = new CourseAdapter(this);
        // Favoritos
        adapter.setFavoriteListener(course -> courseViewModel.toggleFavorite(course));
        binding.rvCourses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCourses.setAdapter(adapter);

        // Control de rol: solo INSTRUCTOR/ADMIN crean cursos
        String role = com.example.proyecto.utils.SharedPrefManager.getInstance(this).getRole();
        boolean canCreate = "INSTRUCTOR".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
        binding.fabAddCourse.setVisibility(canCreate ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    // FASE 9: Buscador funcional
    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {}
            @Override public void onTextChanged(CharSequence s, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    courseViewModel.loadCourses();
                } else {
                    courseViewModel.searchCourses(query);
                }
            }
        });
    }

    // FASE 9: Filtros por categoría y favoritos
    private void setupFilters() {
        binding.chipAll.setOnClickListener(v -> courseViewModel.loadCourses());
        binding.chipFavorites.setOnClickListener(v -> courseViewModel.loadFavorites());
        binding.chipProgramming.setOnClickListener(v -> courseViewModel.filterCourses("Programación", null));
        binding.chipDesign.setOnClickListener(v -> courseViewModel.filterCourses("Diseño", null));
        binding.chipArchitecture.setOnClickListener(v -> courseViewModel.filterCourses("Arquitectura", null));
        binding.chipPrincipiante.setOnClickListener(v -> courseViewModel.filterCourses(null, "Principiante"));
        binding.chipIntermedio.setOnClickListener(v -> courseViewModel.filterCourses(null, "Intermedio"));
        binding.chipAvanzado.setOnClickListener(v -> courseViewModel.filterCourses(null, "Avanzado"));
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            binding.etSearch.setText("");
            binding.chipAll.setChecked(true);
            courseViewModel.loadCourses();
        });

        binding.fabAddCourse.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActivityCreateCourse.class);
            startActivityForResult(intent, 100);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        // Botón perfil - para INSTRUCTOR/ADMIN va al panel instructor
        binding.btnProfile.setOnClickListener(v -> {
            String role = com.example.proyecto.utils.SharedPrefManager.getInstance(this).getRole();
            if ("INSTRUCTOR".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role)) {
                startActivity(new Intent(this, InstructorDashboardActivity.class));
            } else {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void observeViewModel() {
        courseViewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (!isLoading) binding.swipeRefresh.setRefreshing(false);
        });

        courseViewModel.getCourses().observe(this, this::showCourses);
        courseViewModel.getSearchResults().observe(this, this::showCourses);
        courseViewModel.getFavorites().observe(this, this::showCourses);
    }

    private void showCourses(List<Course> courses) {
        if (courses == null) return;
        if (!courses.isEmpty()) {
            binding.rvCourses.setVisibility(View.VISIBLE);
            binding.emptyState.setVisibility(View.GONE);
            adapter.setCourses(courses);
        } else {
            binding.rvCourses.setVisibility(View.GONE);
            binding.emptyState.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Deseas cerrar tu sesión?")
                .setPositiveButton("Sí", (d, w) -> {
                    // Limpiar Room + SharedPrefs correctamente
                    new AuthRepository(getApplicationContext()).logout();
                    navigateToLogin();
                })
                .setNegativeButton("Cancelar", null)
                .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCourseClick(Course course) {
        Intent intent = new Intent(this, CourseDetailActivity.class);
        intent.putExtra("course", course);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            courseViewModel.loadCourses(); // Recargar al crear curso
        }
    }

    private void navigateToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
