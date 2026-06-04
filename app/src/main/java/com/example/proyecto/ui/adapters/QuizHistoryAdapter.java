package com.example.proyecto.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.proyecto.databinding.ItemQuizResultBinding;
import com.example.proyecto.model.QuizResult;
import java.util.ArrayList;
import java.util.List;

public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.ViewHolder> {

    private List<QuizResult> history = new ArrayList<>();

    public void setHistory(List<QuizResult> history) {
        this.history = history;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQuizResultBinding binding = ItemQuizResultBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(history.get(position));
    }

    @Override
    public int getItemCount() {
        return history.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemQuizResultBinding binding;

        public ViewHolder(ItemQuizResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(QuizResult result) {
            binding.tvQuizTitle.setText(result.getQuizTitle());
            binding.tvDate.setText("Completado el: " + result.getDate());
            binding.tvScore.setText(String.format("%.1f/10", result.getScore()));
        }
    }
}
