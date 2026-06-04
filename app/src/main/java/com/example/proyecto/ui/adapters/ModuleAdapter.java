package com.example.proyecto.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.R;
import com.example.proyecto.databinding.ItemModuleBinding;
import com.example.proyecto.model.Module;

import java.util.List;

public class ModuleAdapter extends RecyclerView.Adapter<ModuleAdapter.ModuleViewHolder> {

    private List<Module> modules;
    private LessonAdapter.OnLessonClickListener lessonClickListener;
    private OnQuizClickListener quizClickListener;

    public interface OnQuizClickListener {
        void onQuizClick(Module module);
    }

    public ModuleAdapter(List<Module> modules,
                         LessonAdapter.OnLessonClickListener lessonClickListener,
                         OnQuizClickListener quizClickListener) {
        this.modules = modules;
        this.lessonClickListener = lessonClickListener;
        this.quizClickListener = quizClickListener;
    }

    @NonNull
    @Override
    public ModuleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemModuleBinding binding = ItemModuleBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ModuleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ModuleViewHolder holder, int position) {
        holder.bind(position + 1, modules.get(position), lessonClickListener, quizClickListener);
    }

    @Override
    public int getItemCount() { return modules != null ? modules.size() : 0; }

    static class ModuleViewHolder extends RecyclerView.ViewHolder {
        private final ItemModuleBinding b;

        ModuleViewHolder(ItemModuleBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(int number, Module module,
                  LessonAdapter.OnLessonClickListener lessonListener,
                  OnQuizClickListener quizListener) {

            b.tvModuleTitle.setText(module.getTitle());
            b.tvLessonCount.setText(module.getCompletedLessons() + " / " + module.getTotalLessons());

            // ── Módulo BLOQUEADO ─────────────────────────────────────────
            if (!module.isUnlocked()) {
                b.tvModuleNumber.setText("🔒");
                b.tvModuleStatus.setText("Bloqueado");
                b.tvModuleStatus.setTextColor(
                        itemView.getContext().getColor(R.color.text_secondary));
                b.moduleHeader.setBackgroundColor(
                        itemView.getContext().getColor(R.color.text_secondary));
                b.moduleProgressBar.setProgress(0);
                b.lockedOverlay.setVisibility(View.VISIBLE);
                b.unlockedContent.setVisibility(View.GONE);
                return;
            }

            // ── Módulo DESBLOQUEADO ───────────────────────────────────────
            b.lockedOverlay.setVisibility(View.GONE);
            b.unlockedContent.setVisibility(View.VISIBLE);

            // Número o check si completado
            if (module.isFullyCompleted()) {
                b.tvModuleNumber.setText("✅");
                b.tvModuleStatus.setText("Completado");
                b.tvModuleStatus.setTextColor(
                        itemView.getContext().getColor(R.color.success_green));
                b.moduleHeader.setBackgroundResource(R.drawable.bg_course_architecture);
            } else {
                b.tvModuleNumber.setText(String.valueOf(number));
                b.tvModuleStatus.setText("En curso");
                b.tvModuleStatus.setTextColor(0xFFB0BEC5);
                b.moduleHeader.setBackgroundResource(0); // color por defecto
                b.moduleHeader.setBackgroundColor(
                        itemView.getContext().getColor(R.color.primary_color));
            }

            // Barra de progreso del módulo
            b.moduleProgressBar.setProgress(module.getProgressPercent());

            // RecyclerView de lecciones
            LessonAdapter lessonAdapter = new LessonAdapter(module.getLessons(), lesson -> {
                if (lesson.isLocked()) {
                    Toast.makeText(itemView.getContext(),
                            "🔒 Completa la lección anterior primero",
                            Toast.LENGTH_SHORT).show();
                } else if (lessonListener != null) {
                    lessonListener.onLessonClick(lesson);
                }
            });
            b.rvLessons.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
            b.rvLessons.setAdapter(lessonAdapter);

            // ── Botón QUIZ ────────────────────────────────────────────────
            if (module.isQuizUnlocked()) {
                b.btnTakeQuiz.setText("📝  REALIZAR EVALUACIÓN");
                b.btnTakeQuiz.setEnabled(true);
                b.btnTakeQuiz.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                itemView.getContext().getColor(R.color.secondary_color)));
                b.btnTakeQuiz.setOnClickListener(v -> {
                    if (quizListener != null) quizListener.onQuizClick(module);
                });
            } else {
                int remaining = module.getTotalLessons() - module.getCompletedLessons();
                b.btnTakeQuiz.setText("🔒  Faltan " + remaining + " lección(es) para el examen");
                b.btnTakeQuiz.setEnabled(false);
                b.btnTakeQuiz.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(0xFFBDBDBD));
            }
        }
    }
}
