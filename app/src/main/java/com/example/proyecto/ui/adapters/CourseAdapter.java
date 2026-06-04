package com.example.proyecto.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.R;
import com.example.proyecto.databinding.ItemCourseBinding;
import com.example.proyecto.model.Course;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private List<Course> courses = new ArrayList<>();
    private OnCourseClickListener listener;
    private OnFavoriteClickListener favoriteListener;

    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Course course);
    }

    public CourseAdapter(OnCourseClickListener listener) {
        this.listener = listener;
    }

    public void setFavoriteListener(OnFavoriteClickListener favoriteListener) {
        this.favoriteListener = favoriteListener;
    }

    public void setCourses(List<Course> courses) {
        this.courses = new ArrayList<>(courses);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseBinding binding = ItemCourseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CourseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        holder.bind(courses.get(position), listener, favoriteListener);
    }

    @Override
    public int getItemCount() { return courses.size(); }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        private final ItemCourseBinding b;

        CourseViewHolder(ItemCourseBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(Course course, OnCourseClickListener listener, OnFavoriteClickListener favListener) {
            b.tvCourseTitle.setText(course.getTitle());
            b.tvCourseCategory.setText(course.getCategory());
            b.tvInstructorName.setText("👨‍🏫 " + (course.getInstructorName() != null ? course.getInstructorName() : "Instructor"));

            // Emoji y color de fondo según categoría
            String cat = course.getCategory() != null ? course.getCategory() : "";
            switch (cat) {
                case "Programación":
                    b.bannerContainer.setBackgroundResource(R.drawable.bg_course_programming);
                    b.tvCategoryEmoji.setText("💻");
                    break;
                case "Diseño":
                    b.bannerContainer.setBackgroundResource(R.drawable.bg_course_design);
                    b.tvCategoryEmoji.setText("🎨");
                    break;
                case "Arquitectura":
                    b.bannerContainer.setBackgroundResource(R.drawable.bg_course_architecture);
                    b.tvCategoryEmoji.setText("🏗️");
                    break;
                case "Bases de Datos":
                    b.bannerContainer.setBackgroundResource(R.drawable.bg_course_default);
                    b.tvCategoryEmoji.setText("🗄️");
                    break;
                case "Redes":
                    b.bannerContainer.setBackgroundResource(R.drawable.bg_course_default);
                    b.tvCategoryEmoji.setText("🌐");
                    break;
                default:
                    b.bannerContainer.setBackgroundResource(R.drawable.bg_course_default);
                    b.tvCategoryEmoji.setText("📚");
                    break;
            }

            // Dificultad
            String diff = course.getCategory() != null ? "" : "";
            b.tvDifficulty.setText(getDifficultyLabel(course));

            // Progreso
            int prog = course.getProgress();
            b.courseProgressBar.setProgress(prog);
            b.tvProgressPercent.setText(prog + "%");

            // Favorito
            b.tvFavorite.setText(course.isFavorite() ? "❤️" : "🤍");
            b.tvFavorite.setOnClickListener(v -> {
                if (favListener != null) favListener.onFavoriteClick(course);
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onCourseClick(course);
            });
        }

        private String getDifficultyLabel(Course course) {
            // Intentar obtener de campos del modelo
            return "Ver curso →";
        }
    }
}
