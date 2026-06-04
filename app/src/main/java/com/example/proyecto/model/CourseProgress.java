package com.example.proyecto.model;

public class CourseProgress {
    private Long courseId;
    private int totalModules;
    private int completedModules;
    private double progressPercentage;
    private boolean isCompleted;

    public CourseProgress() {}

    public CourseProgress(Long courseId, int totalModules, int completedModules) {
        this.courseId = courseId;
        this.totalModules = totalModules;
        this.completedModules = completedModules;
        this.progressPercentage = totalModules > 0 ? (completedModules * 100.0) / totalModules : 0;
        this.isCompleted = completedModules >= totalModules;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public int getTotalModules() {
        return totalModules;
    }

    public void setTotalModules(int totalModules) {
        this.totalModules = totalModules;
    }

    public int getCompletedModules() {
        return completedModules;
    }

    public void setCompletedModules(int completedModules) {
        this.completedModules = completedModules;
        updateProgress();
    }

    public double getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(double progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    private void updateProgress() {
        this.progressPercentage = totalModules > 0 ? (completedModules * 100.0) / totalModules : 0;
        this.isCompleted = completedModules >= totalModules;
    }
}
