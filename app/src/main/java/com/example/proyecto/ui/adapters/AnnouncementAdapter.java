package com.example.proyecto.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.data.local.entities.AnnouncementEntity;
import com.example.proyecto.databinding.ItemAnnouncementBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(AnnouncementEntity announcement);
    }

    private List<AnnouncementEntity> announcements = new ArrayList<>();
    private OnDeleteListener listener;
    private static final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public AnnouncementAdapter(OnDeleteListener listener) {
        this.listener = listener;
    }

    public void setAnnouncements(List<AnnouncementEntity> announcements) {
        this.announcements = announcements != null ? announcements : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAnnouncementBinding binding = ItemAnnouncementBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnnouncementEntity ann = announcements.get(position);
        holder.binding.tvTitle.setText(ann.title);
        holder.binding.tvDate.setText(sdf.format(new Date(ann.createdAt)));
        holder.binding.tvContent.setText(ann.content);
        holder.binding.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(ann);
        });
    }

    @Override
    public int getItemCount() {
        return announcements.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemAnnouncementBinding binding;

        ViewHolder(ItemAnnouncementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
