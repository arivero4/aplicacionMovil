package com.example.proyecto.model;

import java.util.HashMap;
import java.util.Map;

public class UserAnalytics {
    private Long userId;
    private int totalCoursesEnrolled;
    private int totalCoursesCompleted;
    private int totalLessonsCompleted;
    private int totalQuizzesTaken;
    private double averageQuizScore;
    private long totalLearningTimeMinutes;
    private int currentStreak; // días consecutivos aprendiendo
    private int longestStreak;
    private Map<String, Integer> categoryProgress;
    private double overallProgress;
    private long lastActivityTime;

    public UserAnalytics() {
        this.categoryProgress = new HashMap<>();
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public int getTotalCoursesEnrolled() { return totalCoursesEnrolled; }
    public void setTotalCoursesEnrolled(int totalCoursesEnrolled) { this.totalCoursesEnrolled = totalCoursesEnrolled; }

    public int getTotalCoursesCompleted() { return totalCoursesCompleted; }
    public void setTotalCoursesCompleted(int totalCoursesCompleted) { this.totalCoursesCompleted = totalCoursesCompleted; }

    public int getTotalLessonsCompleted() { return totalLessonsCompleted; }
    public void setTotalLessonsCompleted(int totalLessonsCompleted) { this.totalLessonsCompleted = totalLessonsCompleted; }

    public int getTotalQuizzesTaken() { return totalQuizzesTaken; }
    public void setTotalQuizzesTaken(int totalQuizzesTaken) { this.totalQuizzesTaken = totalQuizzesTaken; }

    public double getAverageQuizScore() { return averageQuizScore; }
    public void setAverageQuizScore(double averageQuizScore) { this.averageQuizScore = averageQuizScore; }

    public long getTotalLearningTimeMinutes() { return totalLearningTimeMinutes; }
    public void setTotalLearningTimeMinutes(long totalLearningTimeMinutes) { this.totalLearningTimeMinutes = totalLearningTimeMinutes; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getLongestStreak() { return longestStreak; }
    public void setLongestStreak(int longestStreak) { this.longestStreak = longestStreak; }

    public Map<String, Integer> getCategoryProgress() { return categoryProgress; }
    public void setCategoryProgress(Map<String, Integer> categoryProgress) { this.categoryProgress = categoryProgress; }

    public double getOverallProgress() { return overallProgress; }
    public void setOverallProgress(double overallProgress) { this.overallProgress = overallProgress; }

    public long getLastActivityTime() { return lastActivityTime; }
    public void setLastActivityTime(long lastActivityTime) { this.lastActivityTime = lastActivityTime; }

    public String getTotalLearningTimeFormatted() {
        long hours = totalLearningTimeMinutes / 60;
        long minutes = totalLearningTimeMinutes % 60;
        return hours + "h " + minutes + "m";
    }

    public double getCompletionRate() {
        if (totalCoursesEnrolled == 0) return 0;
        return (totalCoursesCompleted * 100.0) / totalCoursesEnrolled;
    }

    public String getMotivationalMessage() {
        if (currentStreak >= 30) return "¡Excelente dedicación! 🎉";
        if (currentStreak >= 7) return "¡Vamos muy bien! 💪";
        if (currentStreak >= 1) return "¡Sigue así! 🌟";
        return "¡Inicia tu racha hoy! 🚀";
    }
}
