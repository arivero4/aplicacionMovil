package com.example.proyecto.model;

public class GradeDetail {
    private Long id;
    private Long courseId;
    private Long userId;
    private double quizAverage;
    private double assignmentAverage;
    private double participationScore;
    private double finalGrade;
    private String letterGrade;
    private String status; // PASSED, FAILED, IN_PROGRESS
    private int completionPercentage;
    private long lastUpdated;

    public GradeDetail() {}

    public GradeDetail(Long courseId, Long userId) {
        this.courseId = courseId;
        this.userId = userId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public double getQuizAverage() { return quizAverage; }
    public void setQuizAverage(double quizAverage) { this.quizAverage = quizAverage; }

    public double getAssignmentAverage() { return assignmentAverage; }
    public void setAssignmentAverage(double assignmentAverage) { this.assignmentAverage = assignmentAverage; }

    public double getParticipationScore() { return participationScore; }
    public void setParticipationScore(double participationScore) { this.participationScore = participationScore; }

    public double getFinalGrade() { return finalGrade; }
    public void setFinalGrade(double finalGrade) {
        this.finalGrade = finalGrade;
        updateLetterGrade();
    }

    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(int completionPercentage) { this.completionPercentage = completionPercentage; }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }

    private void updateLetterGrade() {
        if (finalGrade >= 90) letterGrade = "A";
        else if (finalGrade >= 80) letterGrade = "B";
        else if (finalGrade >= 70) letterGrade = "C";
        else if (finalGrade >= 60) letterGrade = "D";
        else letterGrade = "F";
    }

    public boolean isPassed() {
        return finalGrade >= 60;
    }

    public String getGradeColor() {
        if (finalGrade >= 90) return "#4CAF50"; // Green
        if (finalGrade >= 80) return "#2196F3"; // Blue
        if (finalGrade >= 70) return "#FFC107"; // Amber
        if (finalGrade >= 60) return "#FF9800"; // Orange
        return "#F44336"; // Red
    }
}
