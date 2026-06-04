package com.example.proyecto.model;

public class CourseRecommendation {
    private Long courseId;
    private String courseName;
    private String description;
    private String category;
    private double relevanceScore; // 0-100
    private String reason; // Por qué se recomienda
    private int enrolledStudents;
    private double rating;

    public CourseRecommendation() {}

    public CourseRecommendation(Long courseId, String courseName, double relevanceScore, String reason) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.relevanceScore = relevanceScore;
        this.reason = reason;
    }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getRelevanceScore() { return relevanceScore; }
    public void setRelevanceScore(double relevanceScore) { this.relevanceScore = relevanceScore; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public int getEnrolledStudents() { return enrolledStudents; }
    public void setEnrolledStudents(int enrolledStudents) { this.enrolledStudents = enrolledStudents; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getRelevanceLabel() {
        if (relevanceScore >= 80) return "Muy Recomendado";
        if (relevanceScore >= 60) return "Recomendado";
        if (relevanceScore >= 40) return "Posiblemente Interesante";
        return "Sugerido";
    }
}
