package com.example.proyecto.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.data.local.entities.CourseEntity;
import com.example.proyecto.databinding.ItemInstructorCourseBinding;

import java.util.ArrayList;
import java.util.List;

public class InstructorCourseAdapter extends RecyclerView.Adapter<InstructorCourseAdapter.ViewHolder> {

    public interface OnCourseActionListener {
        void onEdit(CourseEntity course);
        void onDelete(CourseEntity course);
        void onTogglePublish(CourseEntity course, boolean isPublished);
    }

    private List<CourseEntity> courses = new ArrayList<>();
    private OnCourseActionListener listener;

    public InstructorCourseAdapter(OnCourseActionListener listener) {
        this.listener = listener;
    }

    public void setCourses(List<CourseEntity> courses) {
        this.courses = courses != null ? courses : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInstructorCourseBinding binding = ItemInstructorCourseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CourseEntity course = courses.get(position);
        holder.binding.tvCourseName.setText(course.name);
        holder.binding.tvCourseStats.setText(
                course.enrollmentCount + " estudiantes | " + course.totalLessons + " lecciones");
        holder.binding.tvCourseStatus.setText(course.isPublished ? "Publicado" : "Borrador");
        holder.binding.tvCourseStatus.setTextColor(
                course.isPublished
                        ? holder.binding.getRoot().getContext().getColor(com.example.proyecto.R.color.success_green)
                        : holder.binding.getRoot().getContext().getColor(com.example.proyecto.R.color.text_secondary));

        // Prevent listener trigger during bind
        holder.binding.switchPublish.setOnCheckedChangeListener(null);
        holder.binding.switchPublish.setChecked(course.isPublished);
        holder.binding.switchPublish.setOnCheckedChangeListener((btn, checked) -> {
            if (listener != null) listener.onTogglePublish(course, checked);
        });

        holder.binding.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(course);
        });
        holder.binding.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(course);
        });
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemInstructorCourseBinding binding;

        ViewHolder(ItemInstructorCourseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
