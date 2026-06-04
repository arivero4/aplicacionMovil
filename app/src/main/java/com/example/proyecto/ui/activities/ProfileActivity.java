package com.example.proyecto.ui.activities;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.proyecto.R;
import com.example.proyecto.databinding.ActivityProfileBinding;
import com.example.proyecto.ui.adapters.QuizHistoryAdapter;
import com.example.proyecto.ui.viewmodels.ProfileViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private ProfileViewModel viewModel;
    private QuizHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        setupToolbar();
        setupRecyclerView();
        observeViewModel();

        viewModel.loadProfileData();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarProfile);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        binding.toolbarProfile.setNavigationOnClickListener(v -> handleBack());
    }

    private void setupRecyclerView() {
        adapter = new QuizHistoryAdapter();
        binding.rvQuizHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvQuizHistory.setAdapter(adapter);
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            // Se podría añadir un Progress central si fuera necesario
        });

        viewModel.getUserProfile().observe(this, profile -> {
            if (profile != null) {
                binding.tvProfileName.setText(profile.get("fullName"));
                binding.tvProfileEmail.setText(profile.get("email"));
                binding.chipRole.setText(profile.get("role"));
            }
        });

        viewModel.getQuizHistory().observe(this, history -> {
            if (history != null && !history.isEmpty()) {
                binding.emptyQuizHistory.setVisibility(View.GONE);
                binding.rvQuizHistory.setVisibility(View.VISIBLE);
                adapter.setHistory(history);
            } else {
                binding.emptyQuizHistory.setVisibility(View.VISIBLE);
                binding.rvQuizHistory.setVisibility(View.GONE);
            }
        });

        viewModel.getStats().observe(this, s -> {
            if (s != null && s.length == 3) {
                binding.tvStatQuizzes.setText(String.valueOf(s[0]));
                binding.tvStatAverage.setText(s[1] + "%");
                binding.tvStatLessons.setText(String.valueOf(s[2]));
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG)
                        .setAction("REINTENTAR", v -> viewModel.loadProfileData())
                        .show();
            }
        });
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
