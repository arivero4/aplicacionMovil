package com.example.proyecto.model;

public class PushNotification {
    private Long id;
    private Long userId;
    private String title;
    private String message;
    private String type; // COURSE_UPDATE, QUIZ_AVAILABLE, ACHIEVEMENT, FOLLOW, MESSAGE
    private String relatedEntityId;
    private String relatedEntityType;
    private long createdAt;
    private boolean isRead;
    private String actionUrl;

    public PushNotification() {}

    public PushNotification(String title, String message, String type) {
        this.title = title;
        this.message = message;
        this.type = type;
        this.createdAt = System.currentTimeMillis();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRelatedEntityId() { return relatedEntityId; }
    public void setRelatedEntityId(String relatedEntityId) { this.relatedEntityId = relatedEntityId; }

    public String getRelatedEntityType() { return relatedEntityType; }
    public void setRelatedEntityType(String relatedEntityType) { this.relatedEntityType = relatedEntityType; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getActionUrl() { return actionUrl; }
    public void setActionUrl(String actionUrl) { this.actionUrl = actionUrl; }

    public String getIcon() {
        switch (type) {
            case "COURSE_UPDATE": return "📚";
            case "QUIZ_AVAILABLE": return "📝";
            case "ACHIEVEMENT": return "🏆";
            case "FOLLOW": return "👥";
            case "MESSAGE": return "💬";
            default: return "📢";
        }
    }

    public String getTimeAgo() {
        long now = System.currentTimeMillis();
        long diff = now - createdAt;
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (seconds < 60) return "Hace poco";
        if (minutes < 60) return minutes + "m";
        if (hours < 24) return hours + "h";
        return days + "d";
    }
}
