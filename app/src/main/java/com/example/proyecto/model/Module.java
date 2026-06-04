package com.example.proyecto.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Module implements Serializable {
    @SerializedName("id")
    private Long id;

    @SerializedName("title")
    private String title;

    @SerializedName("lessons")
    private List<Lesson> lessons;

    // Estados calculados localmente
    private boolean isUnlocked;    // ¿El módulo está desbloqueado?
    private boolean quizUnlocked;  // ¿El examen está desbloqueado?
    private int completedLessons;  // Cuántas lecciones completó el usuario
    private int totalLessons;      // Total de lecciones del módulo

    public Module() {}

    public Module(Long id, String title, List<Lesson> lessons) {
        this.id = id;
        this.title = title;
        this.lessons = lessons;
        this.totalLessons = lessons != null ? lessons.size() : 0;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public List<Lesson> getLessons() { return lessons; }

    public boolean isUnlocked() { return isUnlocked; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }

    public boolean isQuizUnlocked() { return quizUnlocked; }
    public void setQuizUnlocked(boolean quizUnlocked) { this.quizUnlocked = quizUnlocked; }

    public int getCompletedLessons() { return completedLessons; }
    public void setCompletedLessons(int completedLessons) { this.completedLessons = completedLessons; }

    public int getTotalLessons() { return totalLessons; }
    public void setTotalLessons(int totalLessons) { this.totalLessons = totalLessons; }

    public boolean isFullyCompleted() {
        return totalLessons > 0 && completedLessons >= totalLessons;
    }

    public int getProgressPercent() {
        if (totalLessons == 0) return 0;
        return (completedLessons * 100) / totalLessons;
    }
}
