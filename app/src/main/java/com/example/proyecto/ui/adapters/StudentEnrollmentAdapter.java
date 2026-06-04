package com.example.proyecto.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.databinding.ItemStudentEnrollmentBinding;

import java.util.ArrayList;
import java.util.List;

public class StudentEnrollmentAdapter extends RecyclerView.Adapter<StudentEnrollmentAdapter.ViewHolder> {

    public static class StudentItem {
        public long userId;
        public long courseId;
        public String studentName;
        public String courseName;
        public int progress;

        public StudentItem(long userId, long courseId, String studentName, String courseName, int progress) {
            this.userId = userId;
            this.courseId = courseId;
            this.studentName = studentName;
            this.courseName = courseName;
            this.progress = progress;
        }
    }

    public interface OnStudentClickListener {
        void onStudentClick(StudentItem student);
    }

    private List<StudentItem> students = new ArrayList<>();
    private OnStudentClickListener listener;

    public StudentEnrollmentAdapter(OnStudentClickListener listener) {
        this.listener = listener;
    }

    public void setStudents(List<StudentItem> students) {
        this.students = students != null ? students : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudentEnrollmentBinding binding = ItemStudentEnrollmentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentItem student = students.get(position);
        holder.binding.tvStudentName.setText(student.studentName);
        holder.binding.tvCourseName.setText("Curso: " + student.courseName);
        holder.binding.progressBar.setProgress(student.progress);
        holder.binding.tvProgress.setText(student.progress + "%");
        holder.binding.getRoot().setOnClickListener(v -> {
            if (listener != null) listener.onStudentClick(student);
        });
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemStudentEnrollmentBinding binding;

        ViewHolder(ItemStudentEnrollmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
