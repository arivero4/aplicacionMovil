package com.example.proyecto.model;

public class Certificate {
    private Long id;
    private Long courseId;
    private Long userId;
    private String courseName;
    private String userName;
    private long issuedDate;
    private long expiryDate;
    private String certificateNumber;
    private String downloadUrl;
    private String status; // ISSUED, EXPIRED, REVOKED
    private double finalGrade;
    private boolean isShareable;
    private String shareToken;

    public Certificate() {}

    public Certificate(Long courseId, Long userId, String courseName, String userName) {
        this.courseId = courseId;
        this.userId = userId;
        this.courseName = courseName;
        this.userName = userName;
        this.status = "ISSUED";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public long getIssuedDate() { return issuedDate; }
    public void setIssuedDate(long issuedDate) { this.issuedDate = issuedDate; }

    public long getExpiryDate() { return expiryDate; }
    public void setExpiryDate(long expiryDate) { this.expiryDate = expiryDate; }

    public String getCertificateNumber() { return certificateNumber; }
    public void setCertificateNumber(String certificateNumber) { this.certificateNumber = certificateNumber; }

    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getFinalGrade() { return finalGrade; }
    public void setFinalGrade(double finalGrade) { this.finalGrade = finalGrade; }

    public boolean isShareable() { return isShareable; }
    public void setShareable(boolean shareable) { isShareable = shareable; }

    public String getShareToken() { return shareToken; }
    public void setShareToken(String shareToken) { this.shareToken = shareToken; }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryDate;
    }

    public boolean isValid() {
        return "ISSUED".equals(status) && !isExpired();
    }

    public String getFormattedIssuedDate() {
        return formatDate(issuedDate);
    }

    public String getFormattedExpiryDate() {
        return formatDate(expiryDate);
    }

    private String formatDate(long timestamp) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date(timestamp));
    }

    public String getShareableLink() {
        return "https://proyect.edu/verify/" + shareToken;
    }
}
