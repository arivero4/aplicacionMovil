package com.example.proyecto.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.proyecto.databinding.ItemLessonBinding;
import com.example.proyecto.model.Lesson;
import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    private List<Lesson> lessons;
    private OnLessonClickListener listener;

    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    public LessonAdapter(List<Lesson> lessons, OnLessonClickListener listener) {
        this.lessons = lessons;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLessonBinding binding = ItemLessonBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LessonViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        holder.bind(position + 1, lessons.get(position), listener);
    }

    @Override
    public int getItemCount() { return lessons != null ? lessons.size() : 0; }

    static class LessonViewHolder extends RecyclerView.ViewHolder {
        private final ItemLessonBinding b;

        LessonViewHolder(ItemLessonBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(int number, Lesson lesson, OnLessonClickListener listener) {
            b.tvLessonTitle.setText(lesson.getTitle());

            if (lesson.isLocked()) {
                // 🔒 BLOQUEADA
                b.tvLessonNumber.setText("🔒");
                b.tvLessonStatus.setText("");
                b.tvLessonTitle.setTextColor(0xFFBDBDBD);
                b.tvLessonSubtitle.setText("Completa la lección anterior primero");
                b.tvLessonSubtitle.setTextColor(0xFFBDBDBD);
                itemView.setAlpha(0.6f);
            } else if (lesson.isCompleted()) {
                // ✅ COMPLETADA
                b.tvLessonNumber.setText("✅");
                b.tvLessonStatus.setText("");
                b.tvLessonTitle.setTextColor(
                        itemView.getContext().getColor(com.example.proyecto.R.color.success_green));
                b.tvLessonSubtitle.setText("Completada ✓");
                b.tvLessonSubtitle.setTextColor(
                        itemView.getContext().getColor(com.example.proyecto.R.color.success_green));
                itemView.setAlpha(1f);
            } else {
                // ▶ DISPONIBLE
                b.tvLessonNumber.setText(String.valueOf(number));
                b.tvLessonStatus.setText("›");
                b.tvLessonTitle.setTextColor(
                        itemView.getContext().getColor(com.example.proyecto.R.color.text_primary));
                String content = lesson.getContent();
                b.tvLessonSubtitle.setText(content != null && content.length() > 55
                        ? content.substring(0, 55) + "…" : "Toca para leer");
                b.tvLessonSubtitle.setTextColor(
                        itemView.getContext().getColor(com.example.proyecto.R.color.text_secondary));
                itemView.setAlpha(1f);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onLessonClick(lesson);
            });
        }
    }
}
